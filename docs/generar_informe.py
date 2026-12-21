# -*- coding: utf-8 -*-
"""Genera el informe de la práctica (Informe-3.1.md, Informe-UCHoteles.docx e Informe-UCHoteles.pdf).

1. Une los documentos de docs/ en Informe-3.1.md (fuente en Markdown).
2. Lo convierte a HTML, con portada, índice y las imágenes de docs/diagramas/ y docs/capturas/.
3. Con Microsoft Word (automatización COM) guarda el .docx y exporta el .pdf.

Uso (desde cualquier carpeta):  python docs/generar_informe.py
Requisitos: Python 3 y Microsoft Word instalados. No usa paquetes externos.
"""
import html, os, re, struct, subprocess, sys, tempfile

DOCS = os.path.dirname(os.path.abspath(__file__))
AUTOR = 'Pablo Casal Tejerina'
CURSO = '2026-27'

# ------------------------------------------------------------ 1. Markdown --

SECCIONES = [('2. Supuestos', '3.1-supuestos.md'), ('3. Arquitectura', '3.1-arquitectura.md'),
             ('4. Diseño detallado y comprobación de los casos de uso', '3.1-diseno-detallado.md'),
             ('5. Plan de pruebas', '3.1-plan-pruebas.md'),
             ('6. Implementación de la capa de negocio (práctica 3.2)', '3.2-implementacion.md'),
             ('7. Capa de persistencia con JPA (práctica 3.3)', '3.3-persistencia.md'),
             ('8. Capa de presentación web (práctica 3.4)', '3.4-web.md'),
             ('9. Seguridad (práctica 3.5)', '3.5-seguridad.md')]

RESUMEN = """## 1. Resumen del análisis de la especificación

El análisis completo está en `docs/3.1-analisis-especificacion.md`.

**Sistema.** UCHoteles gestiona la reserva de habitaciones de una cadena hotelera desde una web. Cualquier usuario puede reservar y gestionar sus reservas. Los gerentes, además, gestionan los hoteles. La aplicación móvil no forma parte de la práctica.

**Actores.** *Usuario* y *Gerente Hotel*. El gerente especializa al usuario.

**Casos de uso.**

| Id | Caso de uso | Actor | Relaciones |
|---|---|---|---|
| CU-01 | Buscar hotel por nombre | Usuario | Especializa *Buscar hotel* |
| CU-02 | Buscar hotel por localidad | Usuario | Especializa *Buscar hotel* |
| CU-03 | Reservar | Usuario | «include» Buscar hotel |
| CU-04 | Consultar reserva | Usuario | — |
| CU-05 | Cancelar reserva | Usuario | «include» Consultar reserva |
| CU-06 | Consultar hotel | Gerente | — |
| CU-07 | Consultar reservas por hotel | Gerente | «include» Consultar hotel |
| CU-08 | Modificar habitaciones disponibles | Gerente | «include» Consultar hotel |
| CU-09 | Añadir tipo de habitación en hotel | Gerente | «include» Consultar hotel |
| CU-10 | Eliminar tipo de habitación en hotel | Gerente | «include» Consultar hotel |

**Dominio (Figura 1 de la especificación).** Clases `Hotel`, `Habitacion` (tipo de habitación de un hotel), `Reserva`, la clase asociación `ReservaTipoHabitacion`, `DatosCliente` y `DatosPago`. Enumeraciones `Categoria`, `TipoHabitacion` y `TipoTarjeta`.

**Despliegue (Figura 5 de la especificación).** Un único `UCHoteles.ear`, en GlassFish, con `UCHotelesWeb.war`, `UCHotelesBusiness.jar`, `UCHotelesDAO.jar` y `UCHotelesCommon.jar`. Los datos se guardan en MySQL Server.

**Puntos abiertos.** La especificación deja 13 dudas: tipos de los atributos, multiplicidades, cálculo de disponibilidad por fechas, bloqueo de 10 minutos, fórmula del importe, discrepancias con la interfaz propuesta, etc. Se resuelven con los supuestos de la sección 2.
"""


def seccion(nombre, n):
    out = []
    for l in open(os.path.join(DOCS, nombre), encoding='utf-8').read().splitlines():
        if l.startswith('# '):
            continue
        m = re.match(r'^(#{2,5}) (.*)', l)
        if m:
            txt = m.group(2)
            mm = re.match(r'^(\d+(?:\.\d+)*)\.?\s+(.*)', txt)
            if mm:
                txt = f'{n}.{mm.group(1)} {mm.group(2)}'
            out.append('#' + m.group(1) + ' ' + txt)
        else:
            out.append(l)
    return '\n'.join(out).strip()


def generar_markdown():
    cab = ('# UCHoteles – Informe de la Práctica 3\n\n'
           f'**Procesos de la Ingeniería del Software** · 4º Grado en Ingeniería Informática · Universidad de Cantabria · Curso {CURSO}\n\n'
           'Diseño de una aplicación multicapa basada en componentes: **arquitectura, diseño detallado y plan de pruebas** (práctica 3.1), '
           'e implementación de las capas de **negocio** (práctica 3.2), **persistencia** (práctica 3.3) y **presentación web** (práctica 3.4), y **seguridad** (práctica 3.5).\n\n'
           '> Documento generado con `docs/generar_informe.py` a partir de `3.1-supuestos.md`, `3.1-arquitectura.md`, '
           '`3.1-diseno-detallado.md`, `3.1-plan-pruebas.md`, `3.2-implementacion.md`, `3.3-persistencia.md`, `3.4-web.md` y `3.5-seguridad.md`. Si se cambia uno de ellos, se vuelve a generar. '
           'Los diagramas son las imágenes exportadas del modelo StarUML `docs/modelo/UCHoteles-diseno.mdj`.\n\n'
           '## Índice\n\n1. Resumen del análisis de la especificación\n2. Supuestos\n3. Arquitectura\n'
           '4. Diseño detallado y comprobación de los casos de uso\n5. Plan de pruebas\n'
           '6. Implementación de la capa de negocio (práctica 3.2)\n7. Capa de persistencia con JPA (práctica 3.3)\n8. Capa de presentación web (práctica 3.4)\n9. Seguridad (práctica 3.5)\n\n---\n\n')
    partes = [cab + RESUMEN]
    for titulo, f in SECCIONES:
        partes.append(f'---\n\n## {titulo}\n\n' + seccion(f, titulo.split('.')[0]))
    md = '\n\n'.join(partes) + '\n'
    with open(os.path.join(DOCS, 'Informe-3.1.md'), 'w', encoding='utf-8', newline='\n') as f:
        f.write(md)
    return md

# ---------------------------------------------------------------- 2. HTML --

def inline(t, celda=False):
    t = html.escape(t, quote=False)
    codigos = []
    def guarda(m):
        codigos.append(m.group(1))
        return f'\x00{len(codigos) - 1}\x00'
    t = re.sub(r'`([^`]+)`', guarda, t)  # el código no se interpreta (contiene [*], [1..*]...)
    t = re.sub(r'\*\*(.+?)\*\*', r'<b>\1</b>', t)
    t = re.sub(r'(?<![\w*])\*([^*\s][^*]*?)\*(?![\w*])', r'<i>\1</i>', t)
    def codigo(m):
        c = codigos[int(m.group(1))]
        if celda:  # en tablas, el código puede partirse tras cada punto (si no, desborda la página)
            c = c.replace('.', '.\u200b')
        return '<code>' + c + '</code>'
    return re.sub('\x00(\\d+)\x00', codigo, t)


def png_size(path):
    with open(path, 'rb') as f:
        head = f.read(24)
    return struct.unpack('>II', head[16:24])


def imagen(alt, src):
    path = os.path.join(DOCS, src.replace('/', os.sep))
    w, h = png_size(path)
    ancho = 640  # 17 cm de ancho útil (A4 con márgenes de 2 cm)
    alto = round(h * ancho / w)
    uri = 'file:///' + path.replace('\\', '/')
    return (f'<p class="fig"><img src="{uri}" width="{ancho}" height="{alto}" alt="{html.escape(alt)}"></p>'
            f'<p class="pie">{inline(alt)}</p>')


def md_a_html(md):
    lines = md.splitlines()
    lines = lines[lines.index('## Índice'):]  # la cabecera del .md la sustituye la portada
    out, i = [], 0
    pila = []  # listas abiertas: (tipo, indentación)

    def cerrar_listas(hasta=-1):
        while pila and pila[-1][1] > hasta:
            out.append('</li></%s>' % pila.pop()[0])

    while i < len(lines):
        l = lines[i]
        s = l.strip()
        if not s:
            i += 1
            continue
        m_li = re.match(r'^(\s*)([-*]|\d+\.)\s+(.*)', l)
        if pila and not m_li and l.startswith('  ') and not s.startswith('|'):
            out.append('<br>' + inline(s))  # continuación de un elemento de lista
            i += 1
            continue
        if not m_li:
            cerrar_listas()
        if s.startswith('#'):
            n = len(s) - len(s.lstrip('#'))
            txt = s[n:].strip()
            if n == 1:
                pass  # el título va en la portada
            elif txt == 'Índice':
                out.append('<p class="indice">[[INDICE]]</p>')
                while i + 1 < len(lines) and (not lines[i + 1].strip() or re.match(r'^\d+\. ', lines[i + 1])):
                    i += 1
            else:
                lvl = n - 1
                salto = ' style="page-break-before:always"' if lvl == 1 else ''
                out.append(f'<h{lvl}{salto}>{inline(txt)}</h{lvl}>')
            i += 1
        elif s == '---':
            i += 1
        elif s.startswith('!['):
            m = re.match(r'!\[(.*?)\]\((.*?)\)', s)
            out.append(imagen(m.group(1), m.group(2)))
            i += 1
        elif s.startswith('>'):
            out.append(f'<p class="nota">{inline(s.lstrip("> ").strip())}</p>')
            i += 1
        elif s.startswith('|'):
            rows = []
            while i < len(lines) and lines[i].strip().startswith('|'):
                rows.append([c.strip() for c in lines[i].strip().strip('|').split('|')])
                i += 1
            t = ['<table><tr>' + ''.join(f'<th>{inline(c)}</th>' for c in rows[0]) + '</tr>']
            for r in rows[2:]:
                t.append('<tr>' + ''.join(f'<td>{inline(c, True)}</td>' for c in r) + '</tr>')
            out.append(''.join(t) + '</table>')
        elif m_li:
            ind = len(m_li.group(1))
            tipo = 'ol' if m_li.group(2)[0].isdigit() else 'ul'
            if not pila or ind > pila[-1][1]:
                out.append(f'<{tipo}><li>')
                pila.append((tipo, ind))
            else:
                cerrar_listas(ind)
                if pila and pila[-1][1] == ind:
                    out.append('</li><li>')
                else:
                    out.append(f'<{tipo}><li>')
                    pila.append((tipo, ind))
            out.append(inline(m_li.group(3)))
            i += 1
        else:
            par = [s]
            i += 1
            while i < len(lines) and lines[i].strip() and not re.match(r'^\s*([-*|>#!]|\d+\.\s)', lines[i]):
                par.append(lines[i].strip())
                i += 1
            out.append(f'<p>{inline(" ".join(par))}</p>')
    cerrar_listas()

    portada = f'''
<p class="p1">Práctica 3</p>
<p class="p2">UCHoteles</p>
<p class="p3">Desarrollo de una aplicación multicapa basada en componentes usando Jakarta EE</p>
<p class="p3">Informe de la práctica 3.1: arquitectura, diseño detallado y plan de pruebas</p>
<p class="p3">Práctica 3.2: implementación de la capa de negocio</p>
<p class="p3">Práctica 3.3: capa de persistencia con JPA</p>
<p class="p3">Práctica 3.4: capa de presentación web</p>
<p class="p3">Práctica 3.5: seguridad</p>
<p class="p4">Procesos de la Ingeniería del Software<br>4º Grado en Ingeniería Informática<br>Facultad de Ciencias · Universidad de Cantabria<br>Curso {CURSO}</p>
<p class="p5">{AUTOR}</p>
<p style="page-break-before:always" class="titind">Índice</p>'''
    css = '''
body{font-family:Calibri,Arial,sans-serif;font-size:11pt}
p{margin:0 0 6pt 0;text-align:justify}
h1{font-size:16pt;color:#1F4E79;margin-top:0}
h2{font-size:13pt;color:#2E74B5;margin-top:14pt}
h3{font-size:11.5pt;color:#2E74B5;margin-top:10pt}
h4{font-size:11pt;color:#404040;margin-top:8pt}
table{border-collapse:collapse;width:100%;margin:4pt 0 8pt 0}
th,td{border:1px solid #8EA9C1;padding:2pt 4pt;vertical-align:top;font-size:9pt;text-align:left}
th{background:#DDEBF7}
code{font-family:Consolas,monospace;font-size:9pt}
.nota{border-left:3px solid #9DC3E6;padding-left:6pt;color:#404040;font-size:9.5pt}
.fig{text-align:center;margin-top:6pt}
.pie{text-align:center;font-size:9pt;font-style:italic;color:#404040}
.p1{text-align:center;font-size:16pt;margin-top:120pt;color:#2E74B5}
.p2{text-align:center;font-size:32pt;font-weight:bold;color:#1F4E79}
.p3{text-align:center;font-size:14pt}
.p4{text-align:center;font-size:12pt;margin-top:60pt}
.p5{text-align:center;font-size:14pt;font-weight:bold;margin-top:40pt}
.titind{font-size:16pt;color:#1F4E79;font-weight:bold}
'''
    return (f'<!DOCTYPE html><html lang="es"><head><meta charset="utf-8"><title>Informe UCHoteles</title>'
            f'<style>{css}</style></head><body>{portada}{"".join(out)}</body></html>')

# ---------------------------------------------------------------- 3. Word --

PS = r'''
$ErrorActionPreference = 'Stop'
$html = $args[0]; $docx = $args[1]; $pdf = $args[2]
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
try {
  $doc = $word.Documents.Open($html, $false, $false, $false)
  $doc.PageSetup.TopMargin = 56.7; $doc.PageSetup.BottomMargin = 56.7
  $doc.PageSetup.LeftMargin = 56.7; $doc.PageSetup.RightMargin = 56.7
  foreach ($s in @($doc.InlineShapes)) {
    if ($s.LinkFormat -ne $null) { $s.LinkFormat.SavePictureWithDocument = $true; $s.LinkFormat.BreakLink() }
  }
  foreach ($t in @($doc.Tables)) {
    $t.AllowAutoFit = $true
    if ($t.Columns.Count -ge 5) { $t.Range.Font.Size = 7.5 }
    $t.AutoFitBehavior(1); $t.AutoFitBehavior(2)   # ancho según contenido y luego ajustado a la página
    $t.PreferredWidthType = 2; $t.PreferredWidth = 100
    $t.Rows.Item(1).HeadingFormat = $true
  }
  $r = $doc.Content
  $f = $r.Find
  if ($f.Execute('[[INDICE]]')) {
    $r.Text = ''
    $null = $doc.TablesOfContents.Add($r, $true, 1, 3)
  }
  # numeración de páginas en el pie (centrada)
  $footer = $doc.Sections.Item(1).Footers.Item(1)
  $null = $footer.PageNumbers.Add(1, $false)
  $doc.TablesOfContents.Item(1).Update()
  $doc.SaveAs2($docx, 16)
  $doc.ExportAsFixedFormat($pdf, 17, $false, 0, 0, 1, 1, 0, $true, $true, 1)
  $doc.Close($false)
} finally {
  $word.Quit()
}
'''


def generar_word(html_text):
    tmp = tempfile.mkdtemp(prefix='informe_')
    h = os.path.join(tmp, 'Informe-UCHoteles.html')
    with open(h, 'w', encoding='utf-8') as f:
        f.write(html_text)
    ps = os.path.join(tmp, 'word.ps1')
    with open(ps, 'w', encoding='utf-8-sig') as f:
        f.write(PS)
    docx = os.path.join(DOCS, 'Informe-UCHoteles.docx')
    pdf = os.path.join(DOCS, 'Informe-UCHoteles.pdf')
    subprocess.run(['powershell', '-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', ps, h, docx, pdf], check=True)
    print('Escritos', docx, 'y', pdf)


if __name__ == '__main__':
    md = generar_markdown()
    print('Escrito', os.path.join(DOCS, 'Informe-3.1.md'))
    if '--solo-md' not in sys.argv:
        generar_word(md_a_html(md))
