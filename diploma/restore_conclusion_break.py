from pathlib import Path

from docx import Document
from docx.enum.text import WD_BREAK
from docx.oxml import OxmlElement
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


def has_page_break(paragraph):
    return bool(paragraph._p.xpath(".//w:br[@w:type='page']"))


def insert_paragraph_before(paragraph, style=None):
    new_p = OxmlElement("w:p")
    paragraph._p.addprevious(new_p)
    new_para = Paragraph(new_p, paragraph._parent)
    if style:
        new_para.style = style
    return new_para


def main():
    doc = Document(DOCX)
    for idx, paragraph in enumerate(doc.paragraphs):
        if paragraph.text.strip() == "ЗАКЛЮЧЕНИЕ":
            if idx == 0 or not has_page_break(doc.paragraphs[idx - 1]):
                p = insert_paragraph_before(paragraph, style="Normal")
                p.add_run().add_break(WD_BREAK.PAGE)
            break
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
