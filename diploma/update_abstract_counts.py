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
    paragraph.paragraph_format.space_before = Pt(0)
    paragraph.paragraph_format.space_after = Pt(0)


def main():
    doc = Document(DOCX)
    target = "Магистерская диссертация посвящена разработке цифровой автоматизированной системы университета"
    replacement = (
        "Магистерская диссертация содержит 90 страниц, 18 рисунков, 12 таблиц, 32 источника и 4 приложения. "
        "Работа посвящена разработке цифровой автоматизированной системы университета в виде мобильного Android-приложения. "
        "Она включает анализ предметной области, проектирование архитектуры, реализацию основных пользовательских сценариев, "
        "модуль учета посещаемости, аналитику группы, подготовку к серверной интеграции и проверку бизнес-логики."
    )
    for paragraph in doc.paragraphs:
        if paragraph.text.strip().startswith(target):
            set_text(paragraph, replacement)
            break
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
