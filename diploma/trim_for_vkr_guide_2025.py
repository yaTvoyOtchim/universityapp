from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


REMOVE_STARTS = (
    "При уточнении требований отдельно рассматривался путь студента",
    "Для преподавателя ключевым является не только просмотр сведений",
    "Отдельное внимание уделено качеству исходных данных",
    "Модуль посещаемости рассматривается как жизненный цикл",
    "QR-профиль в работе используется не как декоративная функция",
    "Аналитика посещаемости нужна преподавателю",
    "При анализе предметной области также важно учитывать",
    "Существующие способы ведения учебной информации",
    "Для студента ценность системы заключается",
    "Для преподавателя система должна сокращать",
    "Важным требованием является объяснимость аналитики",
    "Границы дипломного проекта определены",
    "Критерием успешности разработки",
    "Таким образом, первый раздел задает",
    "При описании предметной области важно разделять",
    "Анализ требований показывает",
    "Выбор мобильного приложения как основной формы",
    "Требования к качеству демонстрационной версии",
    "Дополнительным основанием для разработки",
    "При постановке задачи учитывалась демонстрационная ценность",
    "Сформулированные требования образуют основу",
    "С точки зрения навигации приложение разделено",
    "Проектирование состояния экранов основано",
    "Такой подход позволяет тестировать бизнес-логику",
    "При проектировании интерфейсов источников данных",
    "Архитектура приложения построена так",
    "Контракты репозиториев выделены",
    "Модель пользователя отражает реальные ограничения",
    "Развертывание backend целесообразно описать",
    "Docker Compose может использоваться",
    "Логирование серверной части должно фиксировать",
    "Для базы данных следует предусмотреть резервное копирование",
    "Версионирование API желательно",
    "Импорт расписания может стать следующим этапом",
    "Расширенная аналитика может включать динамику",
    "Производительность системы зависит",
    "Перед внедрением пользователям потребуется",
    "Основные риски внедрения",
)


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def clear_paragraph(paragraph):
    for child in list(paragraph._p):
        if child.tag != qn("w:pPr"):
            paragraph._p.remove(child)


def set_heading(paragraph, text):
    paragraph.style = "Heading 1"
    clear_paragraph(paragraph)
    run = paragraph.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(14)
    run.font.bold = True
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    paragraph.paragraph_format.first_line_indent = Cm(0)
    paragraph.paragraph_format.line_spacing = 1.0
    paragraph.paragraph_format.space_before = Pt(0)
    paragraph.paragraph_format.space_after = Pt(0)


def has_page_break(paragraph):
    return bool(paragraph._p.xpath(".//w:br[@w:type='page']"))


def insert_paragraph_before(paragraph):
    new_p = OxmlElement("w:p")
    paragraph._p.addprevious(new_p)
    return Paragraph(new_p, paragraph._parent)


def normalize_source_heading(doc):
    source_idx = next(i for i, p in enumerate(doc.paragraphs) if p.text.strip() == "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ")
    source_p = doc.paragraphs[source_idx]
    set_heading(source_p, "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ")

    for idx in range(source_idx - 1, -1, -1):
        p = doc.paragraphs[idx]
        if p.text.strip():
            break
        delete_paragraph(p)

    source_idx = next(i for i, p in enumerate(doc.paragraphs) if p.text.strip() == "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ")
    if source_idx > 0 and not has_page_break(doc.paragraphs[source_idx - 1]):
        p = insert_paragraph_before(doc.paragraphs[source_idx])
        p.add_run().add_break(WD_BREAK.PAGE)


def main():
    doc = Document(DOCX)
    for paragraph in list(doc.paragraphs):
        if paragraph.text.strip().startswith(REMOVE_STARTS):
            delete_paragraph(paragraph)
    normalize_source_heading(doc)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
