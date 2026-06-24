from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


SECTION3_OLD = "3 РЕАЛИЗАЦИЯ, ТЕСТИРОВАНИЕ И ПОДГОТОВКА К ВНЕДРЕНИЮ ЦИФРОВОЙ АВТОМАТИЗИРОВАННОЙ СИСТЕМЫ"
SECTION3_NEW = "3 РЕАЛИЗАЦИЯ, ТЕСТИРОВАНИЕ И ПОДГОТОВКА К ВНЕДРЕНИЮ"


TOC = [
    ("Введение", 5),
    ("1 АНАЛИЗ ПРЕДМЕТНОЙ ОБЛАСТИ И ПОСТАНОВКА ЗАДАЧИ", 8),
    ("1.1 Характеристика предметной области", 8),
    ("1.2 Анализ существующих решений", 9),
    ("1.3 Постановка цели и задач разработки", 10),
    ("1.4 Требования к программной системе", 11),
    ("2 ПРОЕКТИРОВАНИЕ ЦИФРОВОЙ АВТОМАТИЗИРОВАННОЙ СИСТЕМЫ", 21),
    ("2.1 Общая архитектура системы", 21),
    ("2.2 Проектирование пользовательских ролей", 22),
    ("2.3 Проектирование модели данных", 23),
    ("2.4 Проектирование модуля посещаемости", 24),
    (SECTION3_NEW, 36),
    ("3.1 Выбор средств разработки", 36),
    ("3.2 Реализация мобильного приложения", 37),
    ("3.3 Реализация личных кабинетов", 37),
    ("3.4 Реализация расписания, новостей и успеваемости", 40),
    ("3.5 Реализация учета посещаемости и аналитики", 41),
    ("3.6 Тестирование и оценка качества", 51),
    ("3.6.1 Стратегия тестирования", 51),
    ("3.6.2 Unit-тестирование бизнес-логики", 52),
    ("3.6.3 Проверка пользовательских сценариев", 53),
    ("3.6.4 Оценка результатов разработки", 53),
    ("3.7 Надежность, безопасность и подготовка к внедрению", 60),
    ("3.7.1 Требования к надежности и устойчивости", 60),
    ("3.7.2 Информационная безопасность", 61),
    ("3.7.3 Подготовка к серверной интеграции", 63),
    ("3.7.4 Организационный эффект от внедрения", 66),
    ("Заключение", 75),
    ("Список использованных источников", 76),
    ("Приложения", 80),
]


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def clear_paragraph(paragraph):
    for child in list(paragraph._p):
        if child.tag != qn("w:pPr"):
            paragraph._p.remove(child)


def set_text(paragraph, text, *, first_indent=False, line_spacing=1.0, align=None):
    clear_paragraph(paragraph)
    run = paragraph.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(14)
    run.font.bold = False
    fmt = paragraph.paragraph_format
    fmt.first_line_indent = Cm(1.25) if first_indent else Cm(0)
    fmt.left_indent = Cm(0)
    fmt.space_before = Pt(0)
    fmt.space_after = Pt(0)
    fmt.line_spacing = line_spacing
    if align is not None:
        paragraph.alignment = align


def insert_paragraph_before(paragraph, text="", style=None):
    new_p = OxmlElement("w:p")
    paragraph._p.addprevious(new_p)
    new_para = Paragraph(new_p, paragraph._parent)
    if style:
        new_para.style = style
    if text:
        new_para.add_run(text)
    return new_para


def leader(title, page):
    width = 88
    dots = "." * max(3, width - len(title) - len(str(page)) - 2)
    return f"{title} {dots} {page}"


def main():
    doc = Document(DOCX)

    for p in doc.paragraphs:
        if p.text.strip() == SECTION3_OLD:
            set_text(p, SECTION3_NEW, line_spacing=1.0, align=WD_ALIGN_PARAGRAPH.CENTER)
            p.style = "Heading 1"

    toc_idx = next(i for i, p in enumerate(doc.paragraphs) if p.text.strip() == "СОДЕРЖАНИЕ")
    intro_idx = next(i for i, p in enumerate(doc.paragraphs) if p.text.strip() == "ВВЕДЕНИЕ")
    pagebreak_p = doc.paragraphs[intro_idx - 1]

    for p in list(doc.paragraphs[toc_idx + 1 : intro_idx - 1]):
        delete_paragraph(p)

    for title, page in TOC:
        p = insert_paragraph_before(pagebreak_p, style="Normal")
        set_text(p, leader(title, page), line_spacing=1.5, align=WD_ALIGN_PARAGRAPH.LEFT)

    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
