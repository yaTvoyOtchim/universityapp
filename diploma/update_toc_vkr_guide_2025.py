from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


TOC = [
    ("Введение", 5),
    ("1 АНАЛИЗ ПРЕДМЕТНОЙ ОБЛАСТИ И ПОСТАНОВКА ЗАДАЧИ", 8),
    ("1.1 Характеристика предметной области", 8),
    ("1.2 Анализ существующих решений", 9),
    ("1.3 Постановка цели и задач разработки", 10),
    ("1.4 Требования к программной системе", 11),
    ("2 ПРОЕКТИРОВАНИЕ ЦИФРОВОЙ АВТОМАТИЗИРОВАННОЙ СИСТЕМЫ", 16),
    ("2.1 Общая архитектура системы", 16),
    ("2.2 Проектирование пользовательских ролей", 18),
    ("2.3 Проектирование модели данных", 19),
    ("2.4 Проектирование модуля посещаемости", 21),
    ("3 РЕАЛИЗАЦИЯ, ТЕСТИРОВАНИЕ И ПОДГОТОВКА К ВНЕДРЕНИЮ", 30),
    ("3.1 Выбор средств разработки", 30),
    ("3.2 Реализация мобильного приложения", 31),
    ("3.3 Реализация личных кабинетов", 31),
    ("3.4 Реализация расписания, новостей и успеваемости", 34),
    ("3.5 Реализация учета посещаемости и аналитики", 35),
    ("3.6 Тестирование и оценка качества", 46),
    ("3.6.1 Стратегия тестирования", 46),
    ("3.6.2 Unit-тестирование бизнес-логики", 47),
    ("3.6.3 Проверка пользовательских сценариев", 48),
    ("3.6.4 Оценка результатов разработки", 48),
    ("3.7 Надежность, безопасность и подготовка к внедрению", 55),
    ("3.7.1 Требования к надежности и устойчивости", 55),
    ("3.7.2 Информационная безопасность", 57),
    ("3.7.3 Подготовка к серверной интеграции", 59),
    ("3.7.4 Организационный эффект от внедрения", 65),
    ("Заключение", 74),
    ("Список использованных источников", 76),
    ("Приложение А Фрагменты пользовательского интерфейса", 80),
    ("Приложение Б Фрагменты программного кода", 88),
    ("Приложение В Проект технического задания", 89),
    ("Приложение Г Справка о результатах проверки текста ВКР на наличие заимствований", 90),
]


def clear_paragraph(paragraph):
    for child in list(paragraph._p):
        if child.tag != qn("w:pPr"):
            paragraph._p.remove(child)


def set_text(paragraph, text, *, bold=False, align=WD_ALIGN_PARAGRAPH.LEFT):
    clear_paragraph(paragraph)
    run = paragraph.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(14)
    run.font.bold = bold
    paragraph.alignment = align
    paragraph.paragraph_format.first_line_indent = Cm(0)
    paragraph.paragraph_format.left_indent = Cm(0)
    paragraph.paragraph_format.line_spacing = 1.5
    paragraph.paragraph_format.space_before = Pt(0)
    paragraph.paragraph_format.space_after = Pt(0)


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def insert_paragraph_before(paragraph):
    new_p = OxmlElement("w:p")
    paragraph._p.addprevious(new_p)
    return Paragraph(new_p, paragraph._parent)


def leader(title, page):
    width = 86
    dots = "." * max(3, width - len(title) - len(str(page)) - 2)
    return f"{title} {dots} {page}"


def main():
    doc = Document(DOCX)
    toc_idx = next(i for i, p in enumerate(doc.paragraphs) if p.text.strip() in {"ОГЛАВЛЕНИЕ", "СОДЕРЖАНИЕ"})
    intro_idx = next(i for i, p in enumerate(doc.paragraphs) if p.text.strip() == "ВВЕДЕНИЕ")
    pagebreak = doc.paragraphs[intro_idx - 1]

    set_text(doc.paragraphs[toc_idx], "ОГЛАВЛЕНИЕ", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER)
    doc.paragraphs[toc_idx].style = "Heading 1"

    for paragraph in list(doc.paragraphs[toc_idx + 1 : intro_idx - 1]):
        delete_paragraph(paragraph)

    for title, page in TOC:
        p = insert_paragraph_before(pagebreak)
        set_text(p, leader(title, page))

    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
