# -*- coding: utf-8 -*-
"""Genera docs/modelo/UCHoteles-diseno.mdj (StarUML 7) con el diseño de la práctica 3.1.

Contenido (coherente con docs/3.1-arquitectura.md y docs/3.1-diseno-detallado.md):
  - Diagrama de componentes de las 3 capas (interfaces proporcionadas y requeridas).
  - Diagrama auxiliar con las interfaces completamente especificadas, el tipo de datos
    DisponibilidadHabitacion y las excepciones.
  - Diagrama de clases del diseño detallado.

Uso:  python generar_mdj.py   (escribe UCHoteles-diseno.mdj junto a este script)
"""
import base64, json, os

_ctr = [0]
def nid():
    _ctr[0] += 1
    return base64.b64encode(b'UCHOTEL' + _ctr[0].to_bytes(8, 'big')).decode()

def ref(o):
    return {'$ref': o['_id']}

FONT = 'Arial;13;0'
FONT_B = 'Arial;13;1'
LINE = 15  # alto de una línea de texto en un compartimento

# ---------------------------------------------------------------- modelo ----

def el(t, parent, **kw):
    o = {'_type': t, '_id': nid(), '_parent': ref(parent)}
    o.update(kw)
    return o

def add(parent, child, key='ownedElements'):
    parent.setdefault(key, []).append(child)
    return child

project = {'_type': 'Project', '_id': nid(), 'name': 'UCHoteles - Diseño (Práctica 3.1)'}
modelo = add(project, el('UMLModel', project, name='Diseño'))
pk_arq = add(modelo, el('UMLPackage', modelo, name='Arquitectura'))
pk_dom = add(modelo, el('UMLPackage', modelo, name='Dominio'))
pk_exc = add(modelo, el('UMLPackage', modelo, name='Excepciones'))

# --- dominio (diseño detallado)
def enum(name, lits):
    e = add(pk_dom, el('UMLEnumeration', pk_dom, name=name))
    for l in lits:
        add(e, el('UMLEnumerationLiteral', e, name=l), 'literals')
    return e

Categoria = enum('Categoria', ['ONE_STAR', 'TWO_STARS', 'THREE_STARS', 'FOUR_STARS', 'FIVE_STARS'])
TipoHabitacion = enum('TipoHabitacion', ['INDIVIDUAL', 'DOBLE', 'JUNIOR_SUITE', 'SUITE'])
TipoTarjeta = enum('TipoTarjeta', ['MASTERCARD', 'VISA', 'AMERICAN_EXPRESS'])

def tref(t):
    return ref(t) if isinstance(t, dict) else t

def clase(name, attrs, pkg=pk_dom, t='UMLClass', doc=None):
    c = add(pkg, el(t, pkg, name=name))
    if doc:
        c['documentation'] = doc
    for a in attrs:
        n, ty = a[0], a[1]
        opts = a[2] if len(a) > 2 else {}
        at = el('UMLAttribute', c, name=n, visibility=opts.get('vis', 'private'), type=tref(ty))
        if opts.get('id'):
            at['isID'] = True
        if opts.get('derived'):
            at['isDerived'] = True
        if opts.get('doc'):
            at['documentation'] = opts['doc']
        add(c, at, 'attributes')
    return c

def operacion(owner, name, params, ret=None, ret_mult=None, raises=(), doc=None):
    op = add(owner, el('UMLOperation', owner, name=name), 'operations')
    if doc:
        op['documentation'] = doc
    for p in params:
        pn, pt = p[0], p[1]
        par = el('UMLParameter', op, name=pn, type=tref(pt))
        if len(p) > 2:
            par['multiplicity'] = p[2]
        add(op, par, 'parameters')
    if ret is not None:
        r = el('UMLParameter', op, type=tref(ret), direction='return')
        if ret_mult:
            r['multiplicity'] = ret_mult
        add(op, r, 'parameters')
    if raises:
        op['raisedExceptions'] = [ref(x) for x in raises]
    return op

Hotel = clase('Hotel', [('id', 'Integer', {'id': True}), ('nombre', 'String', {'doc': '{unique} Identifica el hotel en las búsquedas (S12).'}),
                        ('direccion', 'String'), ('localidad', 'String'), ('categoria', Categoria)])
Habitacion = clase('Habitacion', [('id', 'Integer', {'id': True}), ('tipo', TipoHabitacion),
                                  ('precioPorNoche', 'Real'), ('disponibles', 'Integer')],
                   doc='Tipo de habitación de un hotel. {precioPorNoche > 0, disponibles >= 0} (S15). Tipo único por hotel (S16).')
Reserva = clase('Reserva', [('id', 'Integer', {'id': True}), ('fechaEntrada', 'Date'), ('fechaSalida', 'Date'),
                            ('importe', 'Real', {'derived': True, 'doc': 'importe = Σ(numHabitaciones × precioPorNoche) × numNoches() (S3)'})],
                doc='{fechaSalida > fechaEntrada} (S6)')
RTH = clase('ReservaTipoHabitacion', [('id', 'Integer', {'id': True}), ('numHabitaciones', 'Integer'),
                                      ('precioPorNoche', 'Real', {'doc': 'Precio por noche aplicado al reservar (S3).'})])
DatosCliente = clase('DatosCliente', [('id', 'Integer', {'id': True}), ('dni', 'String'), ('nombre', 'String'),
                                      ('primerApellido', 'String'), ('segundoApellido', 'String'), ('email', 'String')])
DatosPago = clase('DatosPago', [('id', 'Integer', {'id': True}), ('tipo', TipoTarjeta), ('numTarjeta', 'String'),
                                ('cvc', 'String'), ('mesCaducidad', 'Integer'), ('anhoCaducidad', 'Integer')])
Disp = clase('DisponibilidadHabitacion', [('habitacion', Habitacion, {'vis': 'public'}), ('libres', 'Integer', {'vis': 'public'})],
             t='UMLDataType', doc='Habitaciones libres de un tipo en las fechas consultadas (S1). No persistente.')

operacion(Hotel, 'habitacionDeTipo', [('tipo', TipoHabitacion)], Habitacion, '0..1')
operacion(Reserva, 'numNoches', [], 'Integer')

# asociaciones del dominio
def asociacion(a, b, b_name=None, b_mult=None, a_mult=None, composite=False, owner=None):
    """Asociación navegable de a hacia b. Si composite, a es el todo."""
    owner = owner or a
    asoc = el('UMLAssociation', owner)
    e1 = {'_type': 'UMLAssociationEnd', '_id': nid(), '_parent': ref(asoc), 'reference': ref(a)}
    e2 = {'_type': 'UMLAssociationEnd', '_id': nid(), '_parent': ref(asoc), 'reference': ref(b), 'navigable': 'navigable'}
    if composite:
        e1['aggregation'] = 'composite'
    if a_mult:
        e1['multiplicity'] = a_mult
    if b_mult:
        e2['multiplicity'] = b_mult
    if b_name:
        e2['name'] = b_name
    asoc['end1'], asoc['end2'] = e1, e2
    add(owner, asoc)
    return asoc

as_hab = asociacion(Hotel, Habitacion, 'habitaciones', '1..*', '1', composite=True)
as_lin = asociacion(Reserva, RTH, 'tiposHabitacion', '1..*', '1', composite=True)
as_cli = asociacion(Reserva, DatosCliente, 'cliente', '1', '1', composite=True)
as_pag = asociacion(Reserva, DatosPago, 'datosPago', '1', '1', composite=True)
as_hot = asociacion(Reserva, Hotel, 'hotel', '1', '*')
as_rh = asociacion(RTH, Habitacion, 'habitacion', '1', '*')

# --- excepciones
def excepcion(name, attrs=()):
    return clase(name, list(attrs), pkg=pk_exc)

AccesoDatos = excepcion('AccesoDatosException')
OpNoValida = excepcion('OperacionNoValidaException', [('motivo', 'String')])
HabNoDisp = excepcion('HabitacionNoDisponibleException', [('tipo', TipoHabitacion)])
BloqueoCad = excepcion('BloqueoCaducadoException')
ResNoAcc = excepcion('ReservaNoAccesibleException')
LimiteCanc = excepcion('LimiteCancelacionException')

# --- arquitectura: interfaces
def interfaz(name):
    return add(pk_arq, el('UMLInterface', pk_arq, name=name))

IConsultaHoteles = interfaz('IConsultaHoteles')
operacion(IConsultaHoteles, 'hotelPorNombre', [('nombre', 'String')], Hotel, '0..1', [AccesoDatos])
operacion(IConsultaHoteles, 'hotelesPorLocalidad', [('localidad', 'String')], Hotel, '*', [AccesoDatos])

IGestionHoteles = interfaz('IGestionHoteles')
operacion(IGestionHoteles, 'anhadirTipoHabitacion', [('nombreHotel', 'String'), ('habitacion', Habitacion)], Hotel, None, [OpNoValida, AccesoDatos])
operacion(IGestionHoteles, 'modificarHabitaciones', [('nombreHotel', 'String'), ('habitaciones', Habitacion, '1..*')], Hotel, None, [OpNoValida, AccesoDatos])
operacion(IGestionHoteles, 'eliminarTipoHabitacion', [('nombreHotel', 'String'), ('tipo', TipoHabitacion)], Hotel, None, [OpNoValida, AccesoDatos])

IRealizarReserva = interfaz('IRealizarReserva')
operacion(IRealizarReserva, 'consultarDisponibilidad', [('nombreHotel', 'String'), ('fechaEntrada', 'Date'), ('fechaSalida', 'Date')], Disp, '*', [OpNoValida, AccesoDatos])
operacion(IRealizarReserva, 'seleccionarHabitaciones', [('seleccion', RTH, '1..*')], 'Real', None, [HabNoDisp, OpNoValida, AccesoDatos])
operacion(IRealizarReserva, 'confirmarReserva', [('cliente', DatosCliente), ('pago', DatosPago)], 'Integer', None, [BloqueoCad, HabNoDisp, OpNoValida, AccesoDatos])

IGestionReservas = interfaz('IGestionReservas')
operacion(IGestionReservas, 'consultarReserva', [('idReserva', 'Integer'), ('dni', 'String')], Reserva, '0..1', [ResNoAcc, AccesoDatos])
operacion(IGestionReservas, 'cancelarReserva', [('idReserva', 'Integer'), ('dni', 'String')], Reserva, '0..1', [ResNoAcc, LimiteCanc, AccesoDatos])

IConsultaReservasHotel = interfaz('IConsultaReservasHotel')
operacion(IConsultaReservasHotel, 'reservasHotel', [('nombreHotel', 'String')], Reserva, '*', [AccesoDatos],
          doc='Ordenadas por fechaEntrada ascendente (S18).')

IHotelesDAO = interfaz('IHotelesDAO')
for n, ps, r, m in [('creaHotel', [('hotel', Hotel)], Hotel, None), ('modificaHotel', [('hotel', Hotel)], Hotel, None),
                    ('eliminaHotel', [('hotel', Hotel)], Hotel, None), ('hotelPorId', [('id', 'Integer')], Hotel, '0..1'),
                    ('hotelPorNombre', [('nombre', 'String')], Hotel, '0..1'),
                    ('hotelesPorLocalidad', [('localidad', 'String')], Hotel, '*'), ('hoteles', [], Hotel, '*')]:
    operacion(IHotelesDAO, n, ps, r, m, [AccesoDatos])

IReservasDAO = interfaz('IReservasDAO')
for n, ps, r, m in [('creaReserva', [('reserva', Reserva)], Reserva, None), ('modificaReserva', [('reserva', Reserva)], Reserva, None),
                    ('eliminaReserva', [('reserva', Reserva)], Reserva, None), ('reservaPorId', [('id', 'Integer')], Reserva, '0..1'),
                    ('reservasPorHotel', [('hotel', Hotel)], Reserva, '*'), ('reservas', [], Reserva, '*')]:
    operacion(IReservasDAO, n, ps, r, m, [AccesoDatos])

# --- arquitectura: componentes
# Un paquete por capa: los componentes de cada capa se agrupan en él (en el modelo y en el diagrama 1).
pk_pre = add(pk_arq, el('UMLPackage', pk_arq, name='Presentación'))
pk_neg = add(pk_arq, el('UMLPackage', pk_arq, name='Negocio'))
pk_dao = add(pk_arq, el('UMLPackage', pk_arq, name='Acceso a datos'))

def componente(name, doc=None):
    pkg = pk_pre if doc.startswith('Capa de presentación') else pk_neg if doc.startswith('Capa de negocio') else pk_dao
    c = add(pkg, el('UMLComponent', pkg, name=name))
    if doc:
        c['documentation'] = doc
    return c

VistaUsuario = componente('VistaUsuario', 'Capa de presentación. CU-01 a CU-05.')
VistaGerente = componente('VistaGerente', 'Capa de presentación. CU-06 a CU-10.')
GestionHoteles = componente('GestionHoteles', 'Capa de negocio. Sin estado.')
ProcesoReserva = componente('ProcesoReserva', 'Capa de negocio. Con estado: una instancia por cliente durante la reserva (S2).')
GestionReservas = componente('GestionReservas', 'Capa de negocio. Sin estado.')
HotelesDAO = componente('HotelesDAO', 'Capa DAO.')
ReservasDAO = componente('ReservasDAO', 'Capa DAO.')

def realiza(comp, itf):
    return add(comp, el('UMLInterfaceRealization', comp, source=ref(comp), target=ref(itf)))

def usa(comp, itf):
    return add(comp, el('UMLDependency', comp, source=ref(comp), target=ref(itf)))

provs = [(GestionHoteles, IConsultaHoteles), (GestionHoteles, IGestionHoteles), (ProcesoReserva, IRealizarReserva),
         (GestionReservas, IGestionReservas), (GestionReservas, IConsultaReservasHotel),
         (HotelesDAO, IHotelesDAO), (ReservasDAO, IReservasDAO)]
reqs = [(VistaUsuario, IConsultaHoteles), (VistaUsuario, IRealizarReserva), (VistaUsuario, IGestionReservas),
        (VistaGerente, IConsultaHoteles), (VistaGerente, IConsultaReservasHotel), (VistaGerente, IGestionHoteles),
        (GestionHoteles, IHotelesDAO), (GestionHoteles, IReservasDAO), (ProcesoReserva, IHotelesDAO),
        (ProcesoReserva, IReservasDAO), (GestionReservas, IHotelesDAO), (GestionReservas, IReservasDAO)]
rel_prov = [(c, i, realiza(c, i)) for c, i in provs]
rel_req = [(c, i, usa(c, i)) for c, i in reqs]

# ---------------------------------------------------------------- vistas ----

def label(parent, text=None, visible=True, bold=False, x=0, y=0, w=None, h=13, **kw):
    v = {'_type': 'LabelView', '_id': nid(), '_parent': ref(parent)}
    if not visible:
        v['visible'] = False
    v['font'] = FONT_B if bold else FONT
    v.update({'left': x, 'top': y})
    if w is not None:
        v['width'] = w
    v['height'] = h
    if text is not None:
        v['text'] = text
    v.update(kw)
    return v

def name_compartment(view, model, x, y, w, stereo=None, from_pkg=None):
    nc = {'_type': 'UMLNameCompartmentView', '_id': nid(), '_parent': ref(view), 'model': ref(model)}
    h = 25 if not stereo else 40
    st = label(nc, stereo, visible=bool(stereo), x=x + 5, y=y + 5, w=w - 10)
    nm = label(nc, model['name'], bold=True, x=x + 5, y=y + (20 if stereo else 7), w=w - 10)
    ns = label(nc, from_pkg, visible=False, x=x, y=y)
    pr = label(nc, None, visible=False, x=x, y=y, horizontalAlignment=1)
    nc['subViews'] = [st, nm, ns, pr]
    nc.update({'font': FONT, 'left': x, 'top': y, 'width': w, 'height': h,
               'stereotypeLabel': ref(st), 'nameLabel': ref(nm), 'namespaceLabel': ref(ns), 'propertyLabel': ref(pr)})
    return nc, h

def compartment(t, view, model, x, y, w, items=None, item_type=None, visible=True):
    c = {'_type': t, '_id': nid(), '_parent': ref(view), 'model': ref(model)}
    h = 10
    if items:
        subs = []
        for i, (m, text) in enumerate(items):
            subs.append({'_type': item_type, '_id': nid(), '_parent': ref(c), 'model': ref(m), 'font': FONT,
                         'left': x + 5, 'top': y + 5 + i * LINE, 'width': w - 10, 'height': 13, 'text': text,
                         'horizontalAlignment': 0})
        c['subViews'] = subs
        h = 8 + LINE * len(items)
    if not visible:
        c['visible'] = False
    c.update({'font': FONT, 'left': x, 'top': y, 'width': w, 'height': h})
    return c, (h if visible else 0)

def type_name(t):
    if isinstance(t, dict) and '$ref' in t:
        return BY_ID[t['$ref']]['name']
    return t

def attr_text(a):
    vis = {'private': '-', 'public': '+', 'protected': '#'}[a.get('visibility', 'public')]
    s = vis + ('/' if a.get('isDerived') else '') + a['name'] + ': ' + type_name(a['type'])
    if a.get('isID'):
        s += ' {id}'
    return s

def op_text(o):
    ps = [p for p in o.get('parameters', []) if p.get('direction') != 'return']
    r = [p for p in o.get('parameters', []) if p.get('direction') == 'return']
    def pt(p):
        s = p['name'] + ': ' + type_name(p['type'])
        if p.get('multiplicity'):
            s += '[' + p['multiplicity'] + ']'
        return s
    s = '+' + o['name'] + '(' + ', '.join(pt(p) for p in ps) + ')'
    if r:
        s += ': ' + type_name(r[0]['type']) + ('[' + r[0]['multiplicity'] + ']' if r[0].get('multiplicity') else '')
    return s

def text_w(s, bold=False):
    return int(len(s) * (7.4 if bold else 6.4)) + 20

def classifier_view(vtype, diagram, model, x, y, w=None, stereo=None, show_attrs=True, show_ops=True,
                    literals=False, stereotypeDisplay=None, fixed=None):
    v = {'_type': vtype, '_id': nid(), '_parent': ref(diagram), 'model': ref(model)}
    attrs = [(a, attr_text(a)) for a in model.get('attributes', [])] if show_attrs else []
    if vtype in ('UMLClassView', 'UMLDataTypeView') and not model.get('operations'):
        show_ops = False
    ops = [(o, op_text(o)) for o in model.get('operations', [])] if show_ops else []
    lits = [(l, l['name']) for l in model.get('literals', [])] if literals else []
    if w is None:
        w = max([text_w(model['name'], True)] + [text_w(t) for _, t in attrs + ops + lits] + [text_w(stereo or '')])
    cy = y
    nc, h = name_compartment(v, model, x, cy, w, stereo)
    cy += h
    ac, h = compartment('UMLAttributeCompartmentView', v, model, x, cy, w, attrs, 'UMLAttributeView', visible=show_attrs)
    cy += h
    oc, h = compartment('UMLOperationCompartmentView', v, model, x, cy, w, ops, 'UMLOperationView', visible=show_ops)
    cy += h
    rc, _ = compartment('UMLReceptionCompartmentView', v, model, x, cy, w, visible=False)
    tc, _ = compartment('UMLTemplateParameterCompartmentView', v, model, x, cy, w, visible=False)
    subs = [nc, ac, oc, rc, tc]
    if literals:
        lc, h = compartment('UMLEnumerationLiteralCompartmentView', v, model, x, cy, w, lits, 'UMLEnumerationLiteralView')
        cy += h
        subs.append(lc)
    height = cy - y
    if fixed:
        w, height = fixed
    v['subViews'] = subs
    v.update({'font': FONT, 'containerChangeable': True, 'left': x, 'top': y, 'width': w, 'height': height})
    if stereotypeDisplay:
        v['stereotypeDisplay'] = stereotypeDisplay
    v.update({'nameCompartment': ref(nc), 'attributeCompartment': ref(ac), 'operationCompartment': ref(oc),
              'receptionCompartment': ref(rc), 'templateParameterCompartment': ref(tc)})
    if not show_attrs:
        v['suppressAttributes'] = True
    if not show_ops:
        v['suppressOperations'] = True
    if literals:
        v['enumerationLiteralCompartment'] = ref(lc)
    add(diagram, v, 'ownedViews')
    return v

def _shift(v, nx, ny):
    dx, dy = nx - v['left'], ny - v['top']
    def mv(o):
        if isinstance(o, dict):
            if 'left' in o and o.get('_type') != 'EdgeLabelView':
                o['left'] += dx; o['top'] += dy
            for k, val in o.items():
                if k != '_parent':
                    mv(val)
        elif isinstance(o, list):
            for x in o:
                mv(x)
    mv(v)

def center(v):
    return (v['left'] + v['width'] / 2, v['top'] + v['height'] / 2)

def edge_label(edge, model, x, y, alpha, distance, pos=None, visible=False):
    l = {'_type': 'EdgeLabelView', '_id': nid(), '_parent': ref(edge), 'model': ref(model)}
    l['visible'] = visible
    l.update({'font': FONT, 'left': x, 'top': y, 'height': 13, 'alpha': alpha, 'distance': distance, 'hostEdge': ref(edge)})
    if pos is not None:
        l['edgePosition'] = pos
    return l

def simple_edge(vtype, diagram, model, tail, head):
    e = {'_type': vtype, '_id': nid(), '_parent': ref(diagram), 'model': ref(model)}
    (x1, y1), (x2, y2) = center(tail), center(head)
    mx, my = (x1 + x2) / 2, (y1 + y2) / 2
    n = edge_label(e, model, mx, my, 1.5707963267948966, 15, 1)
    s = edge_label(e, model, mx, my, 1.5707963267948966, 30, 1, visible=None)
    p = edge_label(e, model, mx, my, -1.5707963267948966, 15, 1)
    e['subViews'] = [n, s, p]
    e.update({'font': FONT, 'head': ref(head), 'tail': ref(tail), 'lineStyle': 1,
              'points': f'{x1:.0f}:{y1:.0f};{x2:.0f}:{y2:.0f}', 'showVisibility': True,
              'nameLabel': ref(n), 'stereotypeLabel': ref(s), 'propertyLabel': ref(p)})
    add(diagram, e, 'ownedViews')
    return e

def assoc_edge(diagram, asoc, tail, head):
    """tail = vista de end1.reference, head = vista de end2.reference."""
    e = {'_type': 'UMLAssociationView', '_id': nid(), '_parent': ref(diagram), 'model': ref(asoc)}
    (x1, y1), (x2, y2) = center(tail), center(head)
    mx, my = (x1 + x2) / 2, (y1 + y2) / 2
    e1, e2 = asoc['end1'], asoc['end2']
    n = edge_label(e, asoc, mx, my, 1.5707963267948966, 15, 1)
    s = edge_label(e, asoc, mx, my, 1.5707963267948966, 30, 1, visible=None)
    p = edge_label(e, asoc, mx, my, -1.5707963267948966, 15, 1)
    tr = edge_label(e, e1, x1, y1, 1.2, 35, 2, visible=bool(e1.get('name')))
    tp = edge_label(e, e1, x1, y1, 0.7853981633974483, 40, 2)
    tm = edge_label(e, e1, x1, y1, -1.2, 25, 2, visible=bool(e1.get('multiplicity')))
    hr = edge_label(e, e2, x2, y2, -1.2, 35, None, visible=bool(e2.get('name')))
    hp = edge_label(e, e2, x2, y2, -0.7853981633974483, 40, None)
    hm = edge_label(e, e2, x2, y2, 1.2, 25, None, visible=bool(e2.get('multiplicity')))
    tq = {'_type': 'UMLQualifierCompartmentView', '_id': nid(), '_parent': ref(e), 'model': ref(e1), 'visible': False,
          'font': FONT, 'left': 0, 'top': 0, 'width': 10, 'height': 10}
    hq = {'_type': 'UMLQualifierCompartmentView', '_id': nid(), '_parent': ref(e), 'model': ref(e2), 'visible': False,
          'font': FONT, 'left': 0, 'top': 0, 'width': 10, 'height': 10}
    e['subViews'] = [n, s, p, tr, tp, tm, hr, hp, hm, tq, hq]
    e.update({'font': FONT, 'head': ref(head), 'tail': ref(tail), 'lineStyle': 1,
              'points': f'{x1:.0f}:{y1:.0f};{x2:.0f}:{y2:.0f}', 'showVisibility': True,
              'nameLabel': ref(n), 'stereotypeLabel': ref(s), 'propertyLabel': ref(p), 'showEndOrder': 'hide',
              'tailRoleNameLabel': ref(tr), 'tailPropertyLabel': ref(tp), 'tailMultiplicityLabel': ref(tm),
              'headRoleNameLabel': ref(hr), 'headPropertyLabel': ref(hp), 'headMultiplicityLabel': ref(hm),
              'tailQualifiersCompartment': ref(tq), 'headQualifiersCompartment': ref(hq)})
    add(diagram, e, 'ownedViews')
    return e

BY_ID = {}
def index(o):
    if isinstance(o, dict):
        if '_id' in o:
            BY_ID[o['_id']] = o
        for v in o.values():
            index(v)
    elif isinstance(o, list):
        for v in o:
            index(v)
index(project)

# --- Diagrama 1: componentes
d_comp = add(pk_arq, el('UMLComponentDiagram', pk_arq, name='1. Arquitectura - Componentes'))
d_comp['ownedViews'] = []
# Columnas de izquierda a derecha: capa de presentación | interfaces de negocio | capa de negocio |
# interfaces DAO | capa DAO. El orden vertical está elegido para que se crucen las menos líneas posibles:
# cada componente de negocio queda a la altura de las interfaces que proporciona.
X_PRE, X_IN, X_NEG, X_ID, X_DAO = 60, 340, 560, 900, 1060
pos = [
    (VistaUsuario, (X_PRE, 150)), (VistaGerente, (X_PRE, 390)),
    (IRealizarReserva, (X_IN, 60)), (IGestionReservas, (X_IN, 170)), (IConsultaReservasHotel, (X_IN, 280)),
    (IConsultaHoteles, (X_IN, 390)), (IGestionHoteles, (X_IN, 500)),
    (ProcesoReserva, (X_NEG, 65)), (GestionReservas, (X_NEG, 230)), (GestionHoteles, (X_NEG, 450)),
    (IReservasDAO, (X_ID, 150)), (IHotelesDAO, (X_ID, 380)),
    (ReservasDAO, (X_DAO, 155)), (HotelesDAO, (X_DAO, 385)),
]
capas = [(pk_pre, [VistaUsuario, VistaGerente]), (pk_neg, [ProcesoReserva, GestionReservas, GestionHoteles]),
         (pk_dao, [ReservasDAO, HotelesDAO])]
comp_w = max(text_w(c['name'], True) + 40 for _, cs in capas for c in cs)
pkg_view = {}
for pkg, cs in capas:  # los paquetes van primero para quedar detrás de los componentes
    pv = {'_type': 'UMLPackageView', '_id': nid(), '_parent': ref(d_comp), 'model': ref(pkg)}
    nc, _ = name_compartment(pv, pkg, 0, 0, 10)
    pv['subViews'] = [nc]
    pv.update({'font': FONT, 'containerChangeable': True, 'nameCompartment': ref(nc), 'containedViews': []})
    add(d_comp, pv, 'ownedViews')
    pkg_view[pkg['_id']] = pv
vc = {}
for m, (x, y) in pos:
    if m['_type'] == 'UMLComponent':
        vc[m['_id']] = classifier_view('UMLComponentView', d_comp, m, x, y, w=comp_w,
                                       show_attrs=False, show_ops=False, fixed=(comp_w, 45))
    else:
        vc[m['_id']] = classifier_view('UMLInterfaceView', d_comp, m, x, y, w=text_w(m['name'], True),
                                       stereo='«interface»', show_attrs=False, show_ops=False,
                                       stereotypeDisplay='icon', fixed=(text_w(m['name'], True), 49))
for pkg, cs in capas:
    pv = pkg_view[pkg['_id']]
    vs = [vc[c['_id']] for c in cs]
    x1 = min(v['left'] for v in vs) - 30
    y1 = min(v['top'] for v in vs) - 55
    x2 = max(v['left'] + v['width'] for v in vs) + 30
    y2 = max(v['top'] + v['height'] for v in vs) + 30
    pv.update({'left': x1, 'top': y1, 'width': x2 - x1, 'height': y2 - y1})
    nc = BY_ID.get(pv['nameCompartment']['$ref']) or pv['subViews'][0]
    _shift(nc, x1, y1 + 15)
    nc['width'] = x2 - x1
    for v in vs:
        pv['containedViews'].append(ref(v))
        v['containerView'] = ref(pv)
for c, i, r in rel_prov:
    simple_edge('UMLInterfaceRealizationView', d_comp, r, vc[c['_id']], vc[i['_id']])
for c, i, r in rel_req:
    simple_edge('UMLDependencyView', d_comp, r, vc[c['_id']], vc[i['_id']])

# --- Diagrama 2: interfaces especificadas, tipo de datos y excepciones
d_itf = add(pk_arq, el('UMLClassDiagram', pk_arq, name='2. Arquitectura - Interfaces'))
d_itf['ownedViews'] = []
y = 20
for itf in [IConsultaHoteles, IGestionHoteles, IRealizarReserva, IGestionReservas, IConsultaReservasHotel]:
    v = classifier_view('UMLInterfaceView', d_itf, itf, 20, y, stereo='«interface»', show_attrs=False,
                        stereotypeDisplay='decoration-label')
    y += v['height'] + 20
y_neg_end = y
y = 20
x_dao = 800
for itf in [IHotelesDAO, IReservasDAO]:
    v = classifier_view('UMLInterfaceView', d_itf, itf, x_dao, y, stereo='«interface»', show_attrs=False,
                        stereotypeDisplay='decoration-label')
    y += v['height'] + 20
v = classifier_view('UMLDataTypeView', d_itf, Disp, x_dao, y, stereo='«dataType»', show_ops=False)
y += v['height'] + 30
ex_x, ex_y = x_dao, y
for i, ex in enumerate([AccesoDatos, OpNoValida, HabNoDisp, BloqueoCad, ResNoAcc, LimiteCanc]):
    col, row = i % 2, i // 2
    classifier_view('UMLClassView', d_itf, ex, ex_x + col * 300, ex_y + row * 75, w=280, show_ops=False)

# --- Diagrama 3: diseño detallado
d_cls = add(pk_dom, el('UMLClassDiagram', pk_dom, name='3. Diseño detallado'))
d_cls['ownedViews'] = []
cv = {}
cv['Hotel'] = classifier_view('UMLClassView', d_cls, Hotel, 40, 40)
cv['Habitacion'] = classifier_view('UMLClassView', d_cls, Habitacion, 0, 340)
_shift(cv['Habitacion'], cv['Hotel']['left'] + (cv['Hotel']['width'] - cv['Habitacion']['width']) / 2, 340)
cv['Reserva'] = classifier_view('UMLClassView', d_cls, Reserva, 760, 40)
cv['RTH'] = classifier_view('UMLClassView', d_cls, RTH, 0, 340)
_shift(cv['RTH'], cv['Reserva']['left'] + (cv['Reserva']['width'] - cv['RTH']['width']) / 2, 340)
cv['DatosCliente'] = classifier_view('UMLClassView', d_cls, DatosCliente, 1240, 20)
cv['DatosPago'] = classifier_view('UMLClassView', d_cls, DatosPago, 1240, 250)
classifier_view('UMLEnumerationView', d_cls, Categoria, 40, 640, stereo='«enumeration»', show_attrs=False, show_ops=False, literals=True)
classifier_view('UMLEnumerationView', d_cls, TipoHabitacion, 260, 640, stereo='«enumeration»', show_attrs=False, show_ops=False, literals=True)
classifier_view('UMLEnumerationView', d_cls, TipoTarjeta, 480, 640, stereo='«enumeration»', show_attrs=False, show_ops=False, literals=True)
classifier_view('UMLDataTypeView', d_cls, Disp, 720, 640, stereo='«dataType»', show_ops=False)
assoc_edge(d_cls, as_hab, cv['Hotel'], cv['Habitacion'])
assoc_edge(d_cls, as_lin, cv['Reserva'], cv['RTH'])
assoc_edge(d_cls, as_cli, cv['Reserva'], cv['DatosCliente'])
assoc_edge(d_cls, as_pag, cv['Reserva'], cv['DatosPago'])
assoc_edge(d_cls, as_hot, cv['Reserva'], cv['Hotel'])
assoc_edge(d_cls, as_rh, cv['RTH'], cv['Habitacion'])

out = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'UCHoteles-diseno.mdj')
with open(out, 'w', encoding='utf-8') as f:
    json.dump(project, f, ensure_ascii=False, indent='\t')
print('Escrito', out)
