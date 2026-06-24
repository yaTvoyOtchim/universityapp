from pathlib import Path

from docx import Document
from docx.oxml.ns import qn
from docx.shared import Cm, Pt


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


def clear_paragraph(paragraph):
    for child in list(paragraph._p):
        if child.tag != qn("w:pPr"):
            paragraph._p.remove(child)


def set_text(paragraph, text):
    clear_paragraph(paragraph)
    run = paragraph.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(14)
    run.font.bold = False
    paragraph.paragraph_format.first_line_indent = Cm(1.25)
    paragraph.paragraph_format.line_spacing = 1.5


def main():
    doc = Document(DOCX)
    for p in doc.paragraphs:
        text = p.text.strip()
        if text.startswith("При проектировании системы была выбрана архитектура"):
            text = text.replace("[11; 12; 13; 24; 25; 26; 27]", "[11; 12; 13; 14; 24; 25; 26; 27]")
            set_text(p, text)
        if text.startswith("Приложение построено на основе одной Activity"):
            text = text.replace(" [14].", ".").replace(" [14]", "")
            set_text(p, text)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
