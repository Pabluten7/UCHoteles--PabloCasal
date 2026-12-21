"""Genera los diagramas de implementación, secuencia y despliegue como SVG (luego Chrome los pasa a PNG)."""
import sys, html, os

OUT = sys.argv[1]
F = 13          # tamaño de letra
LH = 17         # alto de línea
CW = 7.1        # ancho medio de carácter (Arial 13)
MONO_CW = 7.1


def esc(s):
    return html.escape(s, quote=False)


class SVG:
    def __init__(self, w, h):
        self.w, self.h, self.e = w, h, []

    def add(self, s):
        self.e.append(s)

    def text(self, x, y, s, anchor='start', bold=False, italic=False, size=F, fill='#000', under=False):
        st = ''
        if bold: st += 'font-weight:bold;'
        if italic: st += 'font-style:italic;'
        if under: st += 'text-decoration:underline;'
        self.add(f'<text x="{x}" y="{y}" font-size="{size}" text-anchor="{anchor}" style="white-space:pre;{st}" fill="{fill}">{esc(s)}</text>')

    def line(self, x1, y1, x2, y2, dash=False, marker=None, w=1.2):
        d = ' stroke-dasharray="6,4"' if dash else ''
        m = f' marker-end="url(#{marker})"' if marker else ''
        self.add(f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="#000" stroke-width="{w}"{d}{m}/>')

    def poly(self, pts, dash=False, marker=None):
        d = ' stroke-dasharray="6,4"' if dash else ''
        m = f' marker-end="url(#{marker})"' if marker else ''
        p = ' '.join(f'{x},{y}' for x, y in pts)
        self.add(f'<polyline points="{p}" fill="none" stroke="#000" stroke-width="1.2"{d}{m}/>')

    def rect(self, x, y, w, h, fill='#fff', dash=False, rx=0):
        d = ' stroke-dasharray="6,4"' if dash else ''
        self.add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{rx}" fill="{fill}" stroke="#000" stroke-width="1.2"{d}/>')

    def save(self, name):
        defs = '''<defs>
<marker id="tri" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="14" markerHeight="14" orient="auto-start-reverse" markerUnits="userSpaceOnUse"><path d="M0,0 L12,6 L0,12 z" fill="#fff" stroke="#000"/></marker>
<marker id="open" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="11" markerHeight="11" orient="auto" markerUnits="userSpaceOnUse"><path d="M0,0 L12,6 L0,12" fill="none" stroke="#000" stroke-width="1.3"/></marker>
<marker id="fill" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="11" markerHeight="11" orient="auto" markerUnits="userSpaceOnUse"><path d="M0,0 L12,6 L0,12 z" fill="#000"/></marker>
</defs>'''
        s = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{self.w}" height="{self.h}" '
             f'font-family="Arial, Helvetica, sans-serif">{defs}<rect width="100%" height="100%" fill="#fff"/>'
             + ''.join(self.e) + '</svg>')
        open(os.path.join(OUT, name + '.svg'), 'w', encoding='utf8').write(s)


def width_of(lines, pad=16):
    return max(len(l) for l in lines) * CW + pad


def clase(svg, x, y, nombre, ster=None, attrs=(), ops=(), w=None, italic=False, notas=None):
    """Caja de clase UML. Devuelve (x, y, w, h)."""
    cab = ([f'«{ster}»'] if ster else []) + [nombre]
    w = w or width_of(list(cab) + list(attrs) + list(ops))
    h1 = len(cab) * LH + 8
    h2 = max(1, len(attrs)) * LH + 6 if attrs else 8
    h3 = max(1, len(ops)) * LH + 6 if ops else 8
    h = h1 + h2 + h3
    svg.rect(x, y, w, h)
    cy = y + LH
    for i, c in enumerate(cab):
        es_nombre = i == len(cab) - 1
        svg.text(x + w / 2, cy, c, 'middle', bold=es_nombre, italic=italic and es_nombre)
        cy += LH
    svg.line(x, y + h1, x + w, y + h1)
    cy = y + h1 + LH - 2
    for a in attrs:
        svg.text(x + 6, cy, a.lstrip('_'), under=a.startswith('_'))
        cy += LH
    svg.line(x, y + h1 + h2, x + w, y + h1 + h2)
    cy = y + h1 + h2 + LH - 2
    for o in ops:
        svg.text(x + 6, cy, o.lstrip('/'), italic=o.startswith('/'))
        cy += LH
    return x, y, w, h


def interfaz(svg, x, y, nombre, w=None):
    lines = ['«interface»', nombre]
    w = w or width_of(lines)
    h = 2 * LH + 10
    svg.rect(x, y, w, h)
    svg.text(x + w / 2, y + LH, '«interface»', 'middle')
    svg.text(x + w / 2, y + 2 * LH, nombre, 'middle', bold=True, italic=True)
    return x, y, w, h


def nota(svg, x, y, lineas, w=None):
    w = w or width_of(lineas, 22)
    h = len(lineas) * LH + 10
    svg.add(f'<path d="M{x},{y} L{x+w-12},{y} L{x+w},{y+12} L{x+w},{y+h} L{x},{y+h} Z M{x+w-12},{y} L{x+w-12},{y+12} L{x+w},{y+12}" fill="#fff" stroke="#000" stroke-width="1"/>')
    for i, l in enumerate(lineas):
        svg.text(x + 8, y + LH + i * LH, l, size=12)
    return x, y, w, h


# ---------------------------------------------------------------------------------------------
# 1. Capa de negocio y capa web (implementación)
def negocio():
    s = SVG(1540, 980)
    # interfaces de negocio (operaciones en la figura de interfaces)
    xs = [40, 300, 560, 860, 1160]
    noms = ['IConsultaHoteles', 'IGestionHoteles', 'IRealizarReserva', 'IGestionReservas', 'IConsultaReservasHotel']
    ifz = {}
    for x, n in zip(xs, noms):
        ifz[n] = interfaz(s, x, 20, n, 230 if n != 'IConsultaReservasHotel' else 260)
    # vistas Local y Remote de IRealizarReserva, como ejemplo
    yl = 130
    loc = interfaz(s, 470, yl, 'IRealizarReservaLocal', 200)
    rem = interfaz(s, 690, yl, 'IRealizarReservaRemote', 210)
    cx = ifz['IRealizarReserva'][0] + 115
    for b in (loc, rem):
        s.poly([(b[0] + b[2] / 2, b[1]), (b[0] + b[2] / 2, 110), (cx, 110), (cx, 20 + 44)], marker='tri')
    nv = (['Cada interfaz de negocio tiene dos vistas que la extienden:',
                       '<I>Local, @Local, que usa la aplicación, y <I>Remote,',
                       '@Remote, que usan las pruebas de integración. Aquí solo',
                       'se dibujan las de IRealizarReserva. Las operaciones',
                       'de cada interfaz están en la Figura 2.'], 470)

    gh = clase(s, 40, 270, 'GestionHoteles', 'Stateless',
               ['-hotelesDAO : IHotelesDAOLocal {@EJB}', '-reservasDAO : IReservasDAOLocal {@EJB}'],
               ['+hotelPorNombre(nombre : String) : Hotel',
                '+hotelesPorLocalidad(localidad : String) : List<Hotel>',
                '+anhadirTipoHabitacion(nombreHotel : String,',
                '     habitacion : Habitacion) : Hotel {GERENTE}',
                '+modificarHabitaciones(nombreHotel : String,',
                '     habitaciones : List<Habitacion>) : Hotel {GERENTE}',
                '+eliminarTipoHabitacion(nombreHotel : String,',
                '     tipo : TipoHabitacion) : Hotel {GERENTE}',
                '-buscarHotel(nombreHotel : String) : Hotel',
                '-comprobarDatos(h : Habitacion) : void'], 410)
    pr = clase(s, 490, 400, 'ProcesoReserva', 'Stateful',
               ['_+TIEMPO_BLOQUEO : Duration = 10 min',
                '-hotelesDAO : IHotelesDAOLocal {@EJB}', '-reservasDAO : IReservasDAOLocal {@EJB}',
                '-hotel : Hotel', '-fechaEntrada : LocalDate', '-fechaSalida : LocalDate',
                '-seleccion : List<ReservaTipoHabitacion>', '-instanteSeleccion : LocalDateTime'],
               ['+consultarDisponibilidad(nombreHotel : String, fechaEntrada : LocalDate,',
                '     fechaSalida : LocalDate) : List<DisponibilidadHabitacion>',
                '+seleccionarHabitaciones(seleccion : List<ReservaTipoHabitacion>) : double',
                '+confirmarReserva(cliente : DatosCliente, pago : DatosPago) : Integer',
                '-habitacionesPedidas(seleccion : List<ReservaTipoHabitacion>)',
                '     : Map<TipoHabitacion, Integer>',
                '-comprobarDisponibilidad(pedidas : Map<TipoHabitacion, Integer>) : void',
                '-calcularLibres(h : Hotel, entrada : LocalDate, salida : LocalDate)',
                '     : Map<TipoHabitacion, Integer>'], 520)
    gr = clase(s, 1025, 200 + 70, 'GestionReservas', 'Stateless',
               ['_+DIAS_LIMITE_CANCELACION : int = 2',
                '-reservasDAO : IReservasDAOLocal {@EJB}', '-hotelesDAO : IHotelesDAOLocal {@EJB}'],
               ['+consultarReserva(idReserva : Integer, dni : String) : Reserva',
                '+cancelarReserva(idReserva : Integer, dni : String) : Reserva',
                '+reservasHotel(nombreHotel : String) : List<Reserva> {GERENTE}'], 465)
    # realizaciones
    def real(c, n, cxo=None):
        i = ifz[n]
        x0 = cxo if cxo is not None else c[0] + c[2] / 2
        s.line(x0, c[1], i[0] + i[2] / 2, i[1] + i[3], dash=True, marker='tri')
    real(gh, 'IConsultaHoteles', gh[0] + 110)
    real(gh, 'IGestionHoteles', gh[0] + 300)
    s.line(pr[0] + 330, pr[1], rem[0] + rem[2] / 2, rem[1] + rem[3], dash=True, marker='tri')
    s.line(pr[0] + 170, pr[1], loc[0] + loc[2] / 2, loc[1] + loc[3], dash=True, marker='tri')
    real(gr, 'IGestionReservas', gr[0] + 120)
    real(gr, 'IConsultaReservasHotel', gr[0] + 380)
    nota(s, 1025, gr[1] + gr[3] + 20, nv[0], nv[1])
    nota(s, 40, gh[1] + gh[3] + 20, ['Los EJB llevan @PermitAll. {GERENTE} indica',
                                     '@RolesAllowed("GERENTE"). Los DAO se',
                                     'inyectan con @EJB por su vista Local.'], 390)

    # capa web
    wy = pr[1] + pr[3] + 70
    s.add(f'<text x="1400" y="{wy - 12}" font-size="14" font-weight="bold">Capa web</text>')
    s.line(20, wy - 30, 1480, wy - 30, dash=True, w=0.8)
    rb = clase(s, 40, wy, 'ReservaBean', 'Named, SessionScoped',
               ['-consultaHoteles : IConsultaHotelesLocal {@EJB}',
                '-procesoReserva : IRealizarReservaLocal {@EJB}',
                '-nombre, localidad : String', '-hoteles : List<Hotel>',
                '-fechaEntrada, fechaSalida : LocalDate', '-hotel : Hotel',
                '-importe : double', '-cliente : DatosCliente', '-pago : DatosPago',
                '-mesCaducidad, anhoCaducidad, idReserva : Integer'],
               ['+doBuscar() : String', '+doConsultarDisponibilidad(elegido : Hotel) : String',
                '+doReservar() : String', '+doEnviar() : String', '+doCerrar() : String'], 400)
    ls = clase(s, 560, wy + 60, 'LineaSeleccion', None,
               ['-disponibilidad : DisponibilidadHabitacion', '-numHabitaciones : int'], [], 320)
    s.line(rb[0] + rb[2], ls[1] + 30, ls[0], ls[1] + 30, marker='open')
    s.text(ls[0] - 70, ls[1] + 24, '-lineas', size=12)
    s.text(ls[0] - 22, ls[1] + 46, '*', size=12)
    nota(s, 960, wy + 40, ['Cada vista llama a un método do...() del bean.',
                           'El bean usa dos interfaces de negocio:',
                           'IConsultaHoteles para buscar hoteles e',
                           'IRealizarReserva para el proceso de reserva.',
                           'Es de sesión porque cada cliente necesita',
                           'su propio ProcesoReserva (@Stateful).'], 400)
    # dependencias «use» del bean
    s.poly([(rb[0] + 40, rb[1]), (rb[0] + 40, wy - 40), (14, wy - 40), (14, 42), (ifz['IConsultaHoteles'][0], 42)],
           dash=True, marker='open')
    s.text(rb[0] + 46, rb[1] - 6, '«use»', size=12)
    s.poly([(rb[0] + 300, rb[1]), (rb[0] + 300, wy - 50), (460, wy - 50), (460, 152), (loc[0], 152)], dash=True, marker='open')
    s.text(rb[0] + 306, rb[1] - 6, '«use»', size=12)
    s.h = rb[1] + rb[3] + 20
    s.save('3.1-impl-negocio-web')


# ---------------------------------------------------------------------------------------------
# 2. Capa DAO (implementación)
def dao():
    s = SVG(1260, 640)
    ih = interfaz(s, 60, 20, 'IHotelesDAO', 200)
    ir = interfaz(s, 860, 20, 'IReservasDAO', 200)
    ihl = interfaz(s, 20, 120, 'IHotelesDAOLocal', 160)
    ihr = interfaz(s, 200, 120, 'IHotelesDAORemote', 170)
    irl = interfaz(s, 820, 120, 'IReservasDAOLocal', 170)
    irr = interfaz(s, 1010, 120, 'IReservasDAORemote', 180)
    for a, b in ((ihl, ih), (ihr, ih), (irl, ir), (irr, ir)):
        dx = -30 if a in (ihl, irl) else 30
        s.line(a[0] + a[2] / 2, a[1], b[0] + b[2] / 2 + dx, b[1] + b[3], marker='tri')
    g = clase(s, 420, 20, 'DAOGenerico<T>', None,
              ['-claseEntidad : Class<T>'],
              ['/#getEntityManager() : EntityManager',
               '#crea(entidad : T) : T', '#modifica(entidad : T) : T',
               '#elimina(id : Object) : T', '#porId(id : Object) : T',
               '#lista(nombreConsulta : String, parametros : Object...) : List<T>',
               '#unico(nombreConsulta : String, parametros : Object...) : T'], 380, italic=True)
    hd = clase(s, 20, 300, 'HotelesDAO', 'Stateless',
               ['-em : EntityManager', '   {@PersistenceContext(unitName = "UCHotelesPU")}'],
               ['#getEntityManager() : EntityManager',
                '+creaHotel(hotel : Hotel) : Hotel', '+modificaHotel(hotel : Hotel) : Hotel',
                '+eliminaHotel(hotel : Hotel) : Hotel', '+hotelPorId(id : Integer) : Hotel',
                '+hotelPorNombre(nombre : String) : Hotel',
                '+hotelesPorLocalidad(localidad : String) : List<Hotel>',
                '+hoteles() : List<Hotel>'], 390)
    rd = clase(s, 820, 300, 'ReservasDAO', 'Stateless',
               ['-em : EntityManager', '   {@PersistenceContext(unitName = "UCHotelesPU")}'],
               ['#getEntityManager() : EntityManager',
                '+creaReserva(reserva : Reserva) : Reserva', '+modificaReserva(reserva : Reserva) : Reserva',
                '+eliminaReserva(reserva : Reserva) : Reserva', '+reservaPorId(id : Integer) : Reserva',
                '+reservasPorHotel(hotel : Hotel) : List<Reserva>',
                '+reservas() : List<Reserva>'], 400)
    # herencia
    s.poly([(hd[0] + hd[2], hd[1] + 60), (610, hd[1] + 60), (610, g[1] + g[3])], marker='tri')
    s.poly([(rd[0], rd[1] + 60), (610, rd[1] + 60)])
    s.text(420, hd[1] + 52, '«bind» T → Hotel', size=12)
    s.text(650, hd[1] + 52, '«bind» T → Reserva', size=12)
    # realizaciones
    for c, a in ((hd, ihl), (hd, ihr), (rd, irl), (rd, irr)):
        s.line(a[0] + a[2] / 2, c[1], a[0] + a[2] / 2, a[1] + a[3], dash=True, marker='tri')
    nota(s, 420, 420, ['Las operaciones públicas son las de la interfaz y',
                       'delegan en las de DAOGenerico. Las consultas son',
                       'consultas con nombre de las entidades, por ejemplo',
                       'Reserva.porHotel, ordenada por id. Cualquier',
                       'PersistenceException se convierte en',
                       'AccesoDatosException.'], 380)
    s.h = max(hd[1] + hd[3], rd[1] + rd[3], 540) + 20
    s.save('3.1-impl-dao')


# ---------------------------------------------------------------------------------------------
# 3. Secuencia de Reservar
def secuencia():
    s = SVG(1500, 1220)
    vidas = [('Usuario', 60), (':ReservaBean', 300), (':GestionHoteles', 560),
             (':ProcesoReserva', 820), (':HotelesDAO', 1100), (':ReservasDAO', 1360)]
    X = {}
    for n, x in vidas:
        X[n] = x
        if n == 'Usuario':
            s.add(f'<circle cx="{x}" cy="22" r="9" fill="#fff" stroke="#000"/>')
            s.line(x, 31, x, 52); s.line(x - 14, 38, x + 14, 38)
            s.line(x, 52, x - 11, 66); s.line(x, 52, x + 11, 66)
            s.text(x, 84, 'Usuario', 'middle')
        else:
            w = len(n) * CW + 24
            s.rect(x - w / 2, 40, w, 34)
            s.text(x, 62, n, 'middle', under=True)
    ultima = 1190
    for n, x in X.items():
        s.line(x, 90 if n == 'Usuario' else 74, x, ultima, dash=True, w=0.9)
    st = {'y': 120}

    def msg(a, b, texto, ret=False, dy=34, izq=False):
        y = st['y']
        xa, xb = X[a], X[b]
        s.line(xa, y, xb + (-6 if xb > xa else 6), y, dash=ret, marker='open' if ret else 'fill')
        if xb > xa:
            s.text(xa + 8, y - 6, texto, size=12)
        else:
            s.text(xa - 10, y - 6, texto, 'end', size=12)
        st['y'] += dy

    def propio(a, texto, dy=40):
        y = st['y']
        x = X[a]
        s.poly([(x, y), (x + 40, y), (x + 40, y + 18), (x + 6, y + 18)], marker='fill')
        s.text(x + 46, y + 13, texto, size=12)
        st['y'] += dy

    def act(a, y1, y2):
        s.rect(X[a] - 6, y1, 12, y2 - y1)

    def bloque(x1, x2, y1, y2, etiqueta, guardas):
        s.rect(x1, y1, x2 - x1, y2 - y1, fill='none')
        s.add(f'<path d="M{x1},{y1+20} L{x1+34},{y1+20} L{x1+42},{y1+12} L{x1+42},{y1}" fill="#fff" stroke="#000"/>')
        s.text(x1 + 6, y1 + 15, etiqueta, bold=True, size=12)
        for yy, g in guardas:
            if yy != y1:
                s.line(x1, yy, x2, yy, dash=True, w=0.9)
            s.text(X[':ReservaBean'] + 14, yy + 16, g, size=12)

    # 1. buscar hoteles
    y0 = st['y']
    msg('Usuario', ':ReservaBean', '1: doBuscar() [nombre o localidad]')
    msg(':ReservaBean', ':GestionHoteles', '2: hotelPorNombre(nombre) | hotelesPorLocalidad(localidad)')
    msg(':GestionHoteles', ':HotelesDAO', '3: hotelPorNombre(nombre) | hotelesPorLocalidad(localidad)')
    msg(':HotelesDAO', ':GestionHoteles', 'hotel | hoteles', ret=True)
    msg(':GestionHoteles', ':ReservaBean', 'hotel | hoteles', ret=True)
    msg(':ReservaBean', 'Usuario', 'hoteles.xhtml', ret=True, dy=44)
    act(':ReservaBean', y0, st['y'] - 44); act(':GestionHoteles', y0 + 34, y0 + 34 * 4); act(':HotelesDAO', y0 + 68, y0 + 102)
    # 2. disponibilidad
    y0 = st['y']
    msg('Usuario', ':ReservaBean', '4: doConsultarDisponibilidad(hotel) [fechas]')
    msg(':ReservaBean', ':ProcesoReserva', '5: consultarDisponibilidad(nombreHotel, entrada, salida)')
    y1 = st['y']
    msg(':ProcesoReserva', ':HotelesDAO', '6: hotelPorNombre(nombreHotel)')
    msg(':HotelesDAO', ':ProcesoReserva', 'hotel', ret=True)
    propio(':ProcesoReserva', '7: calcularLibres(hotel, entrada, salida)', dy=26)
    s.text(X[':ProcesoReserva'] + 46, st['y'], '(disponibles - habitaciones de las reservas que se solapan)', size=12)
    st['y'] += 26
    msg(':ProcesoReserva', ':ReservasDAO', '8: reservasPorHotel(hotel)')
    msg(':ReservasDAO', ':ProcesoReserva', 'reservas', ret=True)
    msg(':ProcesoReserva', ':ReservaBean', 'List<DisponibilidadHabitacion>', ret=True)
    msg(':ReservaBean', 'Usuario', 'disponibilidad.xhtml', ret=True, dy=44)
    act(':ReservaBean', y0, st['y'] - 44); act(':ProcesoReserva', y0 + 34, st['y'] - 78)
    # 3. seleccionar
    y0 = st['y']
    msg('Usuario', ':ReservaBean', '9: doReservar() [número de habitaciones por tipo]')
    msg(':ReservaBean', ':ProcesoReserva', '10: seleccionarHabitaciones(seleccion)')
    msg(':ProcesoReserva', ':ReservasDAO', '11: reservasPorHotel(hotel)  (comprobarDisponibilidad)')
    msg(':ReservasDAO', ':ProcesoReserva', 'reservas', ret=True, dy=30)
    ya = st['y']
    st['y'] += 40
    s.text(X[':ProcesoReserva'] + 12, st['y'] - 4, 'guarda la selección y la hora', size=12); st['y'] += 26
    msg(':ProcesoReserva', ':ReservaBean', 'importe', ret=True, dy=20)
    yb = st['y']
    st['y'] += 40
    msg(':ProcesoReserva', ':ReservaBean', 'HabitacionNoDisponibleException', ret=True, dy=20)
    bloque(X[':ReservaBean'] - 40, X[':ProcesoReserva'] + 260, ya, st['y'], 'alt',
           [(ya, '[quedan libres]'), (yb, '[no quedan libres]')])
    st['y'] += 26
    msg(':ReservaBean', 'Usuario', 'datosReserva.xhtml (importe) | mensaje de error', ret=True, dy=44)
    act(':ReservaBean', y0, st['y'] - 44); act(':ProcesoReserva', y0 + 34, st['y'] - 80)
    # 4. confirmar
    y0 = st['y']
    msg('Usuario', ':ReservaBean', '12: doEnviar() [datos del cliente y de la tarjeta]')
    msg(':ReservaBean', ':ProcesoReserva', '13: confirmarReserva(cliente, pago)', dy=30)
    ya = st['y']
    st['y'] += 40
    msg(':ProcesoReserva', ':ReservaBean', 'BloqueoCaducadoException', ret=True, dy=20)
    yb = st['y']
    st['y'] += 40
    msg(':ProcesoReserva', ':ReservasDAO', '14: reservasPorHotel(hotel)  (comprobarDisponibilidad)')
    msg(':ReservasDAO', ':ProcesoReserva', 'reservas', ret=True)
    msg(':ProcesoReserva', ':ReservasDAO', '15: creaReserva(reserva)')
    msg(':ReservasDAO', ':ProcesoReserva', 'reserva (con id)', ret=True)
    msg(':ProcesoReserva', ':ReservaBean', 'id', ret=True, dy=26)
    bloque(X[':ReservaBean'] - 40, X[':ReservasDAO'] + 110, ya, st['y'], 'alt',
           [(ya, '[han pasado más de 10 minutos]'), (yb, '[si no]')])
    st['y'] += 26
    msg(':ReservaBean', 'Usuario', 'confirmacion.xhtml (identificador de la reserva)', ret=True, dy=30)
    act(':ReservaBean', y0, st['y'] - 30); act(':ProcesoReserva', y0 + 34, st['y'] - 72)
    s.h = st['y'] + 10
    # recortar líneas de vida
    s.e = [e.replace(f'y2="{ultima}"', f'y2="{s.h - 10}"') for e in s.e]
    s.save('3.1-secuencia-reservar')


# ---------------------------------------------------------------------------------------------
# 4. Despliegue
def nodo(s, x, y, w, h, ster, nombre):
    d = 12
    s.add(f'<path d="M{x},{y+d} L{x+d},{y} L{x+w+d},{y} L{x+w+d},{y+h-d} L{x+w},{y+h} M{x+w},{y+d} L{x+w+d},{y}" fill="#f4f4f4" stroke="#000" stroke-width="1.2"/>')
    s.rect(x, y + d, w, h - d, fill='#fff')
    s.text(x + w / 2, y + d + LH, f'«{ster}»', 'middle')
    s.text(x + w / 2, y + d + 2 * LH, nombre, 'middle', bold=True)


def artefacto(s, x, y, w, nombre, h=44):
    s.rect(x, y, w, h)
    s.add(f'<path d="M{x+w-20},{y+6} L{x+w-10},{y+6} L{x+w-6},{y+10} L{x+w-6},{y+22} L{x+w-20},{y+22} Z" fill="#fff" stroke="#000" stroke-width="0.9"/>')
    s.text(x + w / 2 - 6, y + 18, '«artifact»', 'middle', size=12)
    s.text(x + w / 2 - 6, y + 35, nombre, 'middle', bold=True, size=12)


def despliegue():
    s = SVG(1420, 520)
    nodo(s, 20, 40, 240, 150, 'device', 'PC del cliente')
    nodo(s, 40, 100, 200, 70, 'execution environment', 'Navegador web')
    nodo(s, 380, 20, 1000, 480, 'device', 'Servidor (localhost)')
    nodo(s, 400, 80, 600, 390, 'execution environment', 'GlassFish 7.1.1 (domain1)')
    # ear
    s.rect(420, 150, 330, 290)
    s.text(585, 170, '«artifact»', 'middle', size=12)
    s.text(585, 187, 'UCHoteles.ear', 'middle', bold=True, size=12)
    artefacto(s, 435, 200, 300, 'UCHotelesWeb.war')
    artefacto(s, 435, 254, 300, 'UCHotelesBusiness.jar')
    artefacto(s, 435, 308, 300, 'UCHotelesDAO.jar')
    artefacto(s, 435, 362, 300, 'lib/UCHotelesCommon.jar')
    s.text(585, 426, '(entidades, interfaces, excepciones, persistence.xml)', 'middle', size=11)
    # recursos
    s.rect(770, 150, 210, 100)
    s.text(875, 170, '«JDBC resource»', 'middle', size=12)
    s.text(875, 187, 'jdbc/uchoteles', 'middle', bold=True, size=12)
    s.text(875, 207, 'pool UCHotelesPool', 'middle', size=12)
    s.text(875, 225, 'Connector/J 8.0.30', 'middle', size=12)
    s.rect(770, 280, 210, 100)
    s.text(875, 300, '«security realm»', 'middle', size=12)
    s.text(875, 317, 'file', 'middle', bold=True, size=12)
    s.text(875, 337, 'gerente1, gerente2 (GERENTE)', 'middle', size=12)
    s.text(875, 355, 'cliente1 (USUARIO)', 'middle', size=12)
    nodo(s, 1060, 150, 300, 200, 'execution environment', 'MySQL 8.0.30')
    s.rect(1110, 230, 200, 40)
    s.text(1210, 255, 'BD uchoteles', 'middle', bold=True, size=12)
    s.rect(1110, 285, 200, 40, dash=True)
    s.text(1210, 310, 'BD uchoteles_test (pruebas)', 'middle', size=12)
    # comunicaciones
    s.line(260, 120, 400, 120)
    s.text(268, 92, 'HTTP :8081', size=12)
    s.text(268, 108, 'HTTPS :8181', size=12)
    s.text(268, 140, '(gerente)', size=12)
    s.line(980, 200, 1060, 200)
    s.text(1030, 192, 'JDBC', 'middle', size=12)
    s.text(1030, 218, ':3306', 'middle', size=12)
    s.save('3.1-despliegue')


negocio(); dao(); secuencia(); despliegue()
print('ok')
