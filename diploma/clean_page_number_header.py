from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


def set_run_font(run, size=12, color=(0, 0, 0)):
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(size)
    run.font.bold = False
    run.font.color.rgb = RGBColor(*color)


def remove_all_children(part):
    for child in list(part._element):
        part._element.remove(child)


def add_blank_paragraph(part):
    remove_all_children(part)
    return part.add_paragraph()


def add_page_field(header):
    p = add_blank_paragraph(header)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    run = p.add_run()
    set_run_font(run)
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


def main():
    doc = Document(DOCX)
    for section in doc.sections:
        section.different_first_page_header_footer = True
        add_page_field(section.header)
        add_blank_paragraph(section.first_page_header)
        add_blank_paragraph(section.footer)
        add_blank_paragraph(section.first_page_footer)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
