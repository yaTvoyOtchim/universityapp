from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


def set_run_font(run, size=14, bold=False, color=None):
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(size)
    run.font.bold = bold
    if color:
        run.font.color.rgb = RGBColor(*color)


def clear_paragraph(paragraph):
    for child in list(paragraph._p):
        if child.tag != qn("w:pPr"):
            paragraph._p.remove(child)


def set_text(paragraph, text):
    clear_paragraph(paragraph)
    run = paragraph.add_run(text)
    set_run_font(run)
    paragraph.paragraph_format.first_line_indent = Cm(1.25)
    paragraph.paragraph_format.line_spacing = 1.5


def append_once(paragraph, citation):
    text = paragraph.text.strip()
    if citation in text:
        return
    if text.endswith("."):
        text = text[:-1] + f" {citation}."
    else:
        text = text + f" {citation}"
    set_text(paragraph, text)


def add_clean_page_field(header):
    for p in list(header.paragraphs):
        p._element.getparent().remove(p._element)
    p = header.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    run = p.add_run()
    set_run_font(run, size=12, bold=False, color=(0, 0, 0))
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = " PAGE "
    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    page_text = OxmlElement("w:t")
    page_text.text = "1"
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    run._r.extend([fld_begin, instr, fld_sep, page_text, fld_end])


def clear_part(part):
    for p in list(part.paragraphs):
        p._element.getparent().remove(p._element)
    part.add_paragraph()


def main():
    doc = Document(DOCX)
    for p in doc.paragraphs:
        if p.text.strip().startswith("Приложение построено на основе одной Activity"):
            append_once(p, "[14]")
            break

    for section in doc.sections:
        section.different_first_page_header_footer = True
        add_clean_page_field(section.header)
        clear_part(section.first_page_header)
        clear_part(section.footer)
        clear_part(section.first_page_footer)

    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
