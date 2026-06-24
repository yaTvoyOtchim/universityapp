from pathlib import Path

from docx import Document
from docx.enum.text import WD_BREAK
from docx.oxml import OxmlElement
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


BREAK_BEFORE = (
    "РЕФЕРАТ",
    "СОДЕРЖАНИЕ",
    "ВВЕДЕНИЕ",
    "1 АНАЛИЗ ПРЕДМЕТНОЙ ОБЛАСТИ И ПОСТАНОВКА ЗАДАЧИ",
    "2 ПРОЕКТИРОВАНИЕ ЦИФРОВОЙ АВТОМАТИЗИРОВАННОЙ СИСТЕМЫ",
    "3 РЕАЛИЗАЦИЯ, ТЕСТИРОВАНИЕ И ПОДГОТОВКА К ВНЕДРЕНИЮ",
    "ЗАКЛЮЧЕНИЕ",
    "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ",
    "ПРИЛОЖЕНИЕ А",
    "ПРИЛОЖЕНИЕ Б",
    "ПРИЛОЖЕНИЕ В",
    "ПРИЛОЖЕНИЕ Г",
)


def has_page_break(paragraph):
    return bool(paragraph._p.xpath(".//w:br[@w:type='page']"))


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def insert_paragraph_before(paragraph, style=None):
    new_p = OxmlElement("w:p")
    paragraph._p.addprevious(new_p)
    new_para = Paragraph(new_p, paragraph._parent)
    if style:
        new_para.style = style
    return new_para


def main():
    doc = Document(DOCX)

    for idx, paragraph in reversed(list(enumerate(doc.paragraphs[:-1]))):
        if paragraph.text.strip():
            continue
        if not has_page_break(paragraph):
            continue
        next_text = doc.paragraphs[idx + 1].text.strip()
        if next_text not in BREAK_BEFORE:
            delete_paragraph(paragraph)

    for paragraph in list(doc.paragraphs):
        if paragraph.text.strip() not in BREAK_BEFORE:
            continue
        idx = next((i for i, p in enumerate(doc.paragraphs) if p._p is paragraph._p), None)
        if idx is None or idx == 0:
            continue
        if has_page_break(doc.paragraphs[idx - 1]):
            continue
        p = insert_paragraph_before(paragraph, style="Normal")
        p.add_run().add_break(WD_BREAK.PAGE)

    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
