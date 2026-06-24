from pathlib import Path
import re
import shutil

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml.ns import qn
from docx.shared import Cm, Mm, Pt


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"
BACKUP = ROOT / "yakimenko_diploma_before_vkr_guide_2025.docx"


TITLE_LINES = [
    ("МИНИСТЕРСТВО НАУКИ И ВЫСШЕГО ОБРАЗОВАНИЯ РОССИЙСКОЙ ФЕДЕРАЦИИ", "center", True, 11),
    ("Федеральное государственное бюджетное образовательное учреждение высшего образования", "center", False, 11),
    ("«НАЦИОНАЛЬНЫЙ ИССЛЕДОВАТЕЛЬСКИЙ МОСКОВСКИЙ ГОСУДАРСТВЕННЫЙ СТРОИТЕЛЬНЫЙ УНИВЕРСИТЕТ»", "center", True, 11),
    ("«ПРИАЗОВСКИЙ ГОСУДАРСТВЕННЫЙ ТЕХНИЧЕСКИЙ УНИВЕРСИТЕТ» - филиал", "center", True, 11),
    ("федерального государственного бюджетного образовательного учреждения высшего образования", "center", False, 11),
    ("«Национальный исследовательский Московский государственный строительный университет»", "center", False, 11),
    ("(ПГТУ - филиал НИУ МГСУ)", "center", False, 11),
    ("", "center", False, 6),
    ("Направить на защиту", "left", False, 11),
    ("в Государственную экзаменационную комиссию № ____", "left", False, 11),
    ("Заведующий кафедрой ____________________", "right", False, 11),
    ("«___» ____________ 2026 г.", "right", False, 11),
    ("", "center", False, 6),
    ("ИНСТИТУТ / ФАКУЛЬТЕТ _______________________________", "left", False, 12),
    ("КАФЕДРА _______________________________", "left", False, 12),
    ("КОД И НАИМЕНОВАНИЕ НАПРАВЛЕНИЯ ПОДГОТОВКИ 09.04.01 Информатика и вычислительная техника", "left", False, 12),
    ("ПРОФИЛЬ ПОДГОТОВКИ _______________________________", "left", False, 12),
    ("", "center", False, 8),
    ("ВЫПУСКНАЯ КВАЛИФИКАЦИОННАЯ", "center", True, 14),
    ("РАБОТА", "center", True, 14),
    ("ТЕМА Разработка цифровой автоматизированной системы университета", "center", False, 13),
    ("", "center", False, 8),
    ("Обучающийся: Якименко Никита Дмитриевич __________________", "right", False, 12),
    ("пояснительная записка на ___ стр.,", "right", False, 12),
    ("графическая часть на ___ л.", "right", False, 12),
    ("Руководитель ВКР: ______________________________ __________________", "right", False, 12),
    ("Консультант: ______________________________ __________________", "right", False, 12),
    ("", "center", False, 10),
    ("Мариуполь, 2026 г.", "center", False, 12),
]


ABSTRACT_PARAGRAPHS = [
    "Магистерская диссертация посвящена разработке цифровой автоматизированной системы университета в виде мобильного Android-приложения. Работа включает анализ предметной области, проектирование архитектуры, реализацию основных пользовательских сценариев, модуль учета посещаемости, аналитику группы, подготовку к серверной интеграции и проверку бизнес-логики.",
    "Объектом исследования является процесс цифрового сопровождения учебной деятельности в университете. Предметом исследования являются методы и программные средства автоматизации расписания, новостей, оценок, профиля пользователя и учета посещаемости.",
    "Цель работы состоит в создании прототипа системы, который обеспечивает студентам и преподавателям единый доступ к учебной информации, снижает количество ручных операций и сохраняет готовность к подключению backend и базы данных.",
    "Ключевые слова: цифровой университет, автоматизированная система, мобильное приложение, Android, Kotlin, MVVM, учет посещаемости, QR-код, аналитика, расписание, тестирование.",
    "The master's thesis describes the development of a digital automated university system implemented as an Android mobile application. The system combines student and teacher profiles, schedule, news, grades, QR profile, attendance sessions, group analytics and backend-ready data contracts.",
    "Keywords: digital university, automated system, mobile application, Android, Kotlin, MVVM, attendance tracking, QR code, analytics, schedule, testing.",
]


STRUCTURAL_HEADINGS = {
    "РЕФЕРАТ",
    "ОГЛАВЛЕНИЕ",
    "СОДЕРЖАНИЕ",
    "ВВЕДЕНИЕ",
    "ЗАКЛЮЧЕНИЕ",
    "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ",
}


def set_run_font(run, size=14, bold=False):
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(size)
    run.font.bold = bold


def clear_paragraph(paragraph):
    for child in list(paragraph._p):
        if child.tag != qn("w:pPr"):
            paragraph._p.remove(child)


def set_text(paragraph, text, *, size=14, bold=False, align=None, first_indent=True, line_spacing=1.5):
    clear_paragraph(paragraph)
    run = paragraph.add_run(text)
    set_run_font(run, size=size, bold=bold)
    paragraph.paragraph_format.first_line_indent = Cm(1.25) if first_indent else Cm(0)
    paragraph.paragraph_format.line_spacing = line_spacing
    paragraph.paragraph_format.space_before = Pt(0)
    paragraph.paragraph_format.space_after = Pt(0)
    if align is not None:
        paragraph.alignment = align


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def first_index(doc, predicate):
    for idx, paragraph in enumerate(doc.paragraphs):
        if predicate(paragraph):
            return idx
    raise RuntimeError("Paragraph was not found")


def apply_page_setup(doc):
    for section in doc.sections:
        section.left_margin = Mm(30)
        section.right_margin = Mm(15)
        section.top_margin = Mm(20)
        section.bottom_margin = Mm(20)


def apply_title_page(doc):
    ref_idx = first_index(doc, lambda p: p.text.strip() == "РЕФЕРАТ")
    for paragraph in list(doc.paragraphs[:ref_idx]):
        delete_paragraph(paragraph)
    ref_p = doc.paragraphs[first_index(doc, lambda p: p.text.strip() == "РЕФЕРАТ")]
    for text, alignment, bold, size in TITLE_LINES:
        new_p = ref_p.insert_paragraph_before()
        align = {
            "left": WD_ALIGN_PARAGRAPH.LEFT,
            "center": WD_ALIGN_PARAGRAPH.CENTER,
            "right": WD_ALIGN_PARAGRAPH.RIGHT,
        }[alignment]
        set_text(new_p, text, size=size, bold=bold, align=align, first_indent=False, line_spacing=1.0)
        new_p.paragraph_format.space_after = Pt(1 if text else 3)
    doc.paragraphs[first_index(doc, lambda p: p.text.strip() == "Мариуполь, 2026 г.")].add_run().add_break(WD_BREAK.PAGE)


def apply_abstract(doc):
    ref_idx = first_index(doc, lambda p: p.text.strip() == "РЕФЕРАТ")
    content_idx = first_index(doc, lambda p: p.text.strip() in {"СОДЕРЖАНИЕ", "ОГЛАВЛЕНИЕ"})
    for paragraph in list(doc.paragraphs[ref_idx + 1 : content_idx - 1]):
        delete_paragraph(paragraph)
    anchor = doc.paragraphs[first_index(doc, lambda p: p.text.strip() in {"СОДЕРЖАНИЕ", "ОГЛАВЛЕНИЕ"}) - 1]
    for text in ABSTRACT_PARAGRAPHS:
        p = anchor.insert_paragraph_before()
        set_text(p, text, size=14, bold=False, align=WD_ALIGN_PARAGRAPH.JUSTIFY, first_indent=True, line_spacing=1.5)


def apply_heading_format(doc):
    for paragraph in doc.paragraphs:
        text = paragraph.text.strip()
        if text == "СОДЕРЖАНИЕ":
            set_text(paragraph, "ОГЛАВЛЕНИЕ", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_indent=False, line_spacing=1.0)
            paragraph.style = "Heading 1"
            continue
        if paragraph.style.name.startswith("Heading"):
            is_h1 = paragraph.style.name == "Heading 1"
            should_center = is_h1 and (text in STRUCTURAL_HEADINGS or re.match(r"^\d+\s", text) or text.startswith("ПРИЛОЖЕНИЕ "))
            set_text(
                paragraph,
                text,
                bold=True,
                align=WD_ALIGN_PARAGRAPH.CENTER if should_center else WD_ALIGN_PARAGRAPH.JUSTIFY,
                first_indent=False if should_center else True,
                line_spacing=1.0,
            )


def apply_caption_format(doc):
    for paragraph in doc.paragraphs:
        text = paragraph.text.strip()
        if text.startswith("Таблица "):
            text = re.sub(r" - ", " – ", text)
            set_text(paragraph, text, bold=False, align=WD_ALIGN_PARAGRAPH.LEFT, first_indent=False, line_spacing=1.5)
        elif text.startswith("Рисунок "):
            text = re.sub(r" - ", " – ", text)
            set_text(paragraph, text, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, first_indent=False, line_spacing=1.5)
        elif re.match(r"^ПРИЛОЖЕНИЕ [А-Я]$", text):
            set_text(paragraph, text, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_indent=False, line_spacing=1.0)
        elif text in {
            "Фрагменты пользовательского интерфейса",
            "Фрагменты программного кода",
            "Проект технического задания",
            "Справка о результатах проверки текста ВКР на наличие заимствований",
        }:
            set_text(paragraph, text, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_indent=False, line_spacing=1.0)


def main():
    if not BACKUP.exists():
        shutil.copy2(DOCX, BACKUP)
    doc = Document(DOCX)
    apply_page_setup(doc)
    apply_title_page(doc)
    apply_abstract(doc)
    apply_heading_format(doc)
    apply_caption_format(doc)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
