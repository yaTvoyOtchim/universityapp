from pathlib import Path

from docx import Document
from docx.enum.text import WD_BREAK
from docx.oxml import OxmlElement
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


TARGETS = (
    "1 АНАЛИЗ ПРЕДМЕТНОЙ ОБЛАСТИ И ПОСТАНОВКА ЗАДАЧИ",
    "2 ПРОЕКТИРОВАНИЕ ЦИФРОВОЙ АВТОМАТИЗИРОВАННОЙ СИСТЕМЫ",
    "3 РЕАЛИЗАЦИЯ, ТЕСТИРОВАНИЕ И ПОДГОТОВКА К ВНЕДРЕНИЮ",
    "ЗАКЛЮЧЕНИЕ",
    "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ",
)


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
    for idx, paragraph in list(enumerate(doc.paragraphs)):
        if paragraph.text.strip() in TARGETS:
            current = doc.paragraphs[idx]
            prev = doc.paragraphs[idx - 1] if idx else None
            if prev is not None and has_page_break(prev):
                continue
            p = insert_paragraph_before(current, style="Normal")
            p.add_run().add_break(WD_BREAK.PAGE)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
