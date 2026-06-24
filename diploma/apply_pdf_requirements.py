from pathlib import Path
import re
import shutil

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Mm, Pt, RGBColor
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"
BACKUP = ROOT / "yakimenko_diploma_before_pdf_requirements.docx"


TITLE_LINES = [
    ("МИНИСТЕРСТВО НАУКИ И ВЫСШЕГО ОБРАЗОВАНИЯ РОССИЙСКОЙ ФЕДЕРАЦИИ", "center", True, 11),
    ("Федеральное государственное бюджетное образовательное учреждение высшего образования", "center", False, 11),
    ("«НАЦИОНАЛЬНЫЙ ИССЛЕДОВАТЕЛЬСКИЙ МОСКОВСКИЙ ГОСУДАРСТВЕННЫЙ СТРОИТЕЛЬНЫЙ УНИВЕРСИТЕТ»", "center", True, 11),
    ("ПГТУ - филиал НИУ МГСУ", "center", True, 11),
    ("", "center", False, 8),
    ("ДОПУСТИТЬ К ЗАЩИТЕ", "right", True, 11),
    ("Заведующий кафедрой/руководитель структурного подразделения", "right", False, 11),
    ("____________________ / ____________________", "right", False, 11),
    ("«___» ____________ 2026 г.", "right", False, 11),
    ("", "center", False, 8),
    ("Институт _______________________________", "left", False, 12),
    ("Кафедра _______________________________", "left", False, 12),
    ("Направление подготовки: 09.04.01 Информатика и вычислительная техника", "left", False, 12),
    ("Профиль _______________________________", "left", False, 12),
    ("", "center", False, 10),
    ("ВЫПУСКНАЯ КВАЛИФИКАЦИОННАЯ РАБОТА", "center", True, 14),
    ("ПОЯСНИТЕЛЬНАЯ ЗАПИСКА", "center", True, 14),
    ("на тему: «Разработка цифровой автоматизированной системы университета»", "center", False, 13),
    ("", "center", False, 16),
    ("Обучающийся: Якименко Никита Дмитриевич __________________", "right", False, 12),
    ("Руководитель ВКР: ______________________________ __________________", "right", False, 12),
    ("Консультант: ______________________________ __________________", "right", False, 12),
    ("", "center", False, 24),
    ("Мариуполь 2026", "center", False, 12),
]


SOURCES = [
    "1. ГОСТ 7.32-2017. Система стандартов по информации, библиотечному и издательскому делу. Отчет о научно-исследовательской работе. Структура и правила оформления. - Текст : электронный. - URL: https://docs.cntd.ru/document/1200157208 (дата обращения: 26.05.2026).",
    "2. ГОСТ Р 7.0.100-2018. Система стандартов по информации, библиотечному и издательскому делу. Библиографическая запись. Библиографическое описание. Общие требования и правила составления. - Текст : электронный. - URL: https://docs.cntd.ru/document/1200161674 (дата обращения: 26.05.2026).",
    "3. ГОСТ Р 2.105-2019. Единая система конструкторской документации. Общие требования к текстовым документам. - Текст : электронный. - URL: https://docs.cntd.ru/document/1200164120 (дата обращения: 26.05.2026).",
    "4. ГОСТ Р 7.0.5-2008. Система стандартов по информации, библиотечному и издательскому делу. Библиографическая ссылка. Общие требования и правила составления. - Текст : электронный. - URL: https://docs.cntd.ru/document/1200063713 (дата обращения: 26.05.2026).",
    "5. ГОСТ 7.9-95. Система стандартов по информации, библиотечному и издательскому делу. Реферат и аннотация. Общие требования. - Текст : электронный. - URL: https://docs.cntd.ru/document/1200004382 (дата обращения: 26.05.2026).",
    "6. Федеральный закон от 29.12.2012 № 273-ФЗ «Об образовании в Российской Федерации». - Текст : электронный. - URL: https://www.consultant.ru/document/cons_doc_LAW_140174/ (дата обращения: 26.05.2026).",
    "7. Федеральный закон от 27.07.2006 № 149-ФЗ «Об информации, информационных технологиях и о защите информации». - Текст : электронный. - URL: https://www.consultant.ru/document/cons_doc_LAW_61798/ (дата обращения: 26.05.2026).",
    "8. ГОСТ 19.201-78. Единая система программной документации. Техническое задание. Требования к содержанию и оформлению. - Текст : непосредственный.",
    "9. ГОСТ 34.602-2020. Информационная технология. Комплекс стандартов на автоматизированные системы. Техническое задание на создание автоматизированной системы. - Текст : непосредственный.",
    "10. ГОСТ 34.201-2020. Информационная технология. Комплекс стандартов на автоматизированные системы. Виды, комплектность и обозначение документов при создании автоматизированных систем. - Текст : непосредственный.",
    "11. Android Developers. Guide to app architecture. - Текст : электронный. - URL: https://developer.android.com/topic/libraries/architecture/guide (дата обращения: 26.05.2026).",
    "12. Android Developers. Modern Android app architecture. - Текст : электронный. - URL: https://developer.android.com/courses/pathways/android-architecture (дата обращения: 26.05.2026).",
    "13. Android Developers. ViewModel overview. - Текст : электронный. - URL: https://developer.android.com/topic/libraries/architecture/viewmodel (дата обращения: 26.05.2026).",
    "14. Android Developers. Navigation component. - Текст : электронный. - URL: https://developer.android.com/guide/navigation (дата обращения: 26.05.2026).",
    "15. Material Design. Material Design 3. - Текст : электронный. - URL: https://m3.material.io/ (дата обращения: 26.05.2026).",
    "16. Square. Retrofit: A type-safe HTTP client for Android and the JVM. - Текст : электронный. - URL: https://github.com/square/retrofit (дата обращения: 26.05.2026).",
    "17. ZXing. Multi-format 1D/2D barcode image processing library. - Текст : электронный. - URL: https://github.com/zxing/zxing (дата обращения: 26.05.2026).",
    "18. JUnit 4 Documentation. - Текст : электронный. - URL: https://junit.org/junit4/ (дата обращения: 26.05.2026).",
    "19. Gradle User Manual. - Текст : электронный. - URL: https://docs.gradle.org/current/userguide/userguide.html (дата обращения: 26.05.2026).",
    "20. PostgreSQL Documentation. - Текст : электронный. - URL: https://www.postgresql.org/docs/ (дата обращения: 26.05.2026).",
    "21. Ktor Documentation. - Текст : электронный. - URL: https://ktor.io/docs/ (дата обращения: 26.05.2026).",
    "22. Jones, M., Bradley, J., Sakimura, N. JSON Web Token (JWT) : RFC 7519. - Текст : электронный. - URL: https://www.rfc-editor.org/rfc/rfc7519 (дата обращения: 26.05.2026).",
    "23. OWASP Mobile Application Security Verification Standard. - Текст : электронный. - URL: https://mas.owasp.org/MASVS/ (дата обращения: 26.05.2026).",
    "24. Fowler, M. Patterns of Enterprise Application Architecture. - Boston : Addison-Wesley, 2002. - 560 p. - Текст : непосредственный.",
    "25. Sommerville, I. Software Engineering. - 10th ed. - Boston : Pearson, 2015. - 816 p. - Текст : непосредственный.",
    "26. Pressman, R. S., Maxim, B. R. Software Engineering: A Practitioner's Approach. - 9th ed. - New York : McGraw-Hill Education, 2019. - 896 p. - Текст : непосредственный.",
    "27. Gamma, E., Helm, R., Johnson, R., Vlissides, J. Design Patterns: Elements of Reusable Object-Oriented Software. - Boston : Addison-Wesley, 1994. - 395 p. - Текст : непосредственный.",
    "28. Kotlin Documentation. Coroutines guide. - Текст : электронный. - URL: https://kotlinlang.org/docs/coroutines-guide.html (дата обращения: 26.05.2026).",
    "29. Kotlin Documentation. Kotlin language documentation. - Текст : электронный. - URL: https://kotlinlang.org/docs/home.html (дата обращения: 26.05.2026).",
    "30. Kotlin Documentation. Coding conventions. - Текст : электронный. - URL: https://kotlinlang.org/docs/coding-conventions.html (дата обращения: 26.05.2026).",
    "31. ISO/IEC/IEEE 29148:2018. Systems and software engineering - Life cycle processes - Requirements engineering. - Текст : непосредственный.",
    "32. ГОСТ 2.301-68. Единая система конструкторской документации. Форматы. - Текст : непосредственный.",
]


HEADING_REPLACEMENTS = {
    "1 Анализ предметной области и постановка задачи": ("1 АНАЛИЗ ПРЕДМЕТНОЙ ОБЛАСТИ И ПОСТАНОВКА ЗАДАЧИ", "Heading 1"),
    "2 Проектирование цифровой автоматизированной системы": ("2 ПРОЕКТИРОВАНИЕ ЦИФРОВОЙ АВТОМАТИЗИРОВАННОЙ СИСТЕМЫ", "Heading 1"),
    "3 Реализация программной системы": ("3 РЕАЛИЗАЦИЯ, ТЕСТИРОВАНИЕ И ПОДГОТОВКА К ВНЕДРЕНИЮ", "Heading 1"),
    "4 Тестирование и оценка качества": ("3.6 Тестирование и оценка качества", "Heading 2"),
    "4.1 Стратегия тестирования": ("3.6.1 Стратегия тестирования", "Heading 3"),
    "4.2 Unit-тестирование бизнес-логики": ("3.6.2 Unit-тестирование бизнес-логики", "Heading 3"),
    "4.3 Проверка пользовательских сценариев": ("3.6.3 Проверка пользовательских сценариев", "Heading 3"),
    "4.4 Оценка результатов разработки": ("3.6.4 Оценка результатов разработки", "Heading 3"),
    "5 Надежность, безопасность и подготовка к внедрению": ("3.7 Надежность, безопасность и подготовка к внедрению", "Heading 2"),
    "5.1 Требования к надежности и устойчивости": ("3.7.1 Требования к надежности и устойчивости", "Heading 3"),
    "5.2 Информационная безопасность": ("3.7.2 Информационная безопасность", "Heading 3"),
    "5.3 Подготовка к серверной интеграции": ("3.7.3 Подготовка к серверной интеграции", "Heading 3"),
    "5.4 Организационный эффект от внедрения": ("3.7.4 Организационный эффект от внедрения", "Heading 3"),
}


TOC_PREFIXES = (
    "Введение",
    "1 ",
    "1.1 ",
    "1.2 ",
    "1.3 ",
    "1.4 ",
    "2 ",
    "2.1 ",
    "2.2 ",
    "2.3 ",
    "2.4 ",
    "3 ",
    "3.1 ",
    "3.2 ",
    "3.3 ",
    "3.4 ",
    "3.5 ",
    "3.6 ",
    "3.6.1 ",
    "3.6.2 ",
    "3.6.3 ",
    "3.6.4 ",
    "3.7 ",
    "3.7.1 ",
    "3.7.2 ",
    "3.7.3 ",
    "3.7.4 ",
    "Заключение",
    "Список использованных источников",
    "Приложения",
)


def set_run_font(run, size=14, bold=False, color=None):
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    run.font.size = Pt(size)
    run.font.bold = bold
    if color:
        run.font.color.rgb = RGBColor(*color)


def clear_paragraph(paragraph):
    for child in list(paragraph._p):
        if child.tag != qn("w:pPr"):
            paragraph._p.remove(child)


def set_text(paragraph, text, *, size=14, bold=False, align=None, first_indent=True, line_spacing=1.5):
    clear_paragraph(paragraph)
    run = paragraph.add_run(text)
    set_run_font(run, size=size, bold=bold)
    fmt = paragraph.paragraph_format
    fmt.line_spacing = line_spacing
    fmt.space_before = Pt(0)
    fmt.space_after = Pt(0)
    fmt.first_line_indent = Cm(1.25) if first_indent else Cm(0)
    if align:
        paragraph.alignment = align
    return paragraph


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def insert_paragraph_before(paragraph, text="", style=None):
    new_p = OxmlElement("w:p")
    paragraph._p.addprevious(new_p)
    new_para = Paragraph(new_p, paragraph._parent)
    if style:
        new_para.style = style
    if text:
        new_para.add_run(text)
    return new_para


def insert_paragraph_after(paragraph, text="", style=None):
    new_p = OxmlElement("w:p")
    paragraph._p.addnext(new_p)
    new_para = Paragraph(new_p, paragraph._parent)
    if style:
        new_para.style = style
    if text:
        new_para.add_run(text)
    return new_para


def has_page_break(paragraph):
    return bool(paragraph._p.xpath(".//w:br[@w:type='page']"))


def first_index(doc, predicate):
    for i, paragraph in enumerate(doc.paragraphs):
        if predicate(paragraph):
            return i
    raise ValueError("Required paragraph was not found")


def apply_title_page(doc):
    ref_idx = first_index(doc, lambda p: p.text.strip() == "РЕФЕРАТ")
    ref_p = doc.paragraphs[ref_idx]
    for paragraph in list(doc.paragraphs[:ref_idx]):
        delete_paragraph(paragraph)

    anchor = ref_p
    created = []
    for text, alignment, bold, size in TITLE_LINES:
        p = insert_paragraph_before(anchor, style="Normal")
        align = {
            "left": WD_ALIGN_PARAGRAPH.LEFT,
            "center": WD_ALIGN_PARAGRAPH.CENTER,
            "right": WD_ALIGN_PARAGRAPH.RIGHT,
        }[alignment]
        set_text(p, text, size=size, bold=bold, align=align, first_indent=False, line_spacing=1.0)
        p.paragraph_format.space_after = Pt(2 if text else 4)
        created.append(p)

    created[-1].add_run().add_break(WD_BREAK.PAGE)


def apply_page_setup(doc):
    for section in doc.sections:
        section.top_margin = Mm(20)
        section.bottom_margin = Mm(20)
        section.left_margin = Mm(30)
        section.right_margin = Mm(10)
        section.different_first_page_header_footer = True
        clear_header_footer(section.first_page_header)
        clear_header_footer(section.first_page_footer)
        clear_header_footer(section.footer)
        clear_header_footer(section.header)
        p = section.header.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.first_line_indent = Cm(0)
        run = p.add_run()
        set_run_font(run, size=12, bold=False, color=(0, 0, 0))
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


def clear_header_footer(part):
    for paragraph in list(part.paragraphs):
        clear_paragraph(paragraph)
        paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
        paragraph.paragraph_format.first_line_indent = Cm(0)


def apply_tasks(doc):
    intro_task = (
        "Для достижения поставленной цели сформулированы три задачи, соответствующие трем основным разделам пояснительной записки: "
        "1) проанализировать предметную область, существующие решения, нормативные требования и требования к проектируемой системе; "
        "2) спроектировать архитектуру цифровой автоматизированной системы, пользовательские роли, модель данных, модуль посещаемости и backend-ready контракты; "
        "3) реализовать прототип мобильного приложения, выполнить UX-полировку, тестирование, оценку качества, подготовку к безопасному внедрению и дальнейшему подключению базы данных."
    )
    for p in doc.paragraphs:
        if p.text.strip().startswith("Для достижения поставленной цели сформулированы"):
            set_text(p, intro_task)
            break

    for p in doc.paragraphs:
        if p.text.strip().startswith("Количество задач приведено"):
            set_text(
                p,
                "Количество задач приведено в соответствие с требованиями к структуре ВКР: каждая задача раскрывается в одном из трех основных разделов работы.",
            )
            break

    idx = first_index(doc, lambda p: p.text.strip() == "Задачи работы:")
    tasks = [
        "1. проанализировать предметную область цифровизации учебного процесса университета, существующие решения, нормативные требования и требования к проектируемой системе;",
        "2. спроектировать архитектуру цифровой автоматизированной системы, пользовательские роли, модель данных, модуль учета посещаемости и структуру обмена с backend;",
        "3. реализовать мобильное Android-приложение, выполнить UX-полировку, тестирование бизнес-логики, оценку качества, меры надежности и подготовку к подключению базы данных.",
    ]
    for offset, text in enumerate(tasks, start=1):
        p = doc.paragraphs[idx + offset]
        set_text(p, text)
    for p in list(doc.paragraphs[idx + 4 : idx + 8]):
        if re.match(r"^[4-9]\.", p.text.strip()):
            delete_paragraph(p)


def apply_headings(doc):
    for p in doc.paragraphs:
        original = p.text.strip()
        if original in HEADING_REPLACEMENTS:
            new_text, style = HEADING_REPLACEMENTS[original]
            p.style = style
            set_text(
                p,
                new_text,
                bold=False,
                align=WD_ALIGN_PARAGRAPH.CENTER if style == "Heading 1" else WD_ALIGN_PARAGRAPH.LEFT,
                first_indent=False if style == "Heading 1" else True,
                line_spacing=1.0,
            )
        elif original in {"ВВЕДЕНИЕ", "ЗАКЛЮЧЕНИЕ", "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ"}:
            p.style = "Heading 1"
            set_text(p, original, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, first_indent=False, line_spacing=1.0)


def append_once(paragraph, citation):
    text = paragraph.text.strip()
    if citation in text:
        return
    if text.endswith("."):
        text = text[:-1] + f" {citation}."
    else:
        text = text + f" {citation}"
    set_text(paragraph, text)


def apply_citations(doc):
    if any("Оформление пояснительной записки, списка источников" in p.text for p in doc.paragraphs):
        inserted = True
    else:
        inserted = False
    if not inserted:
        for i, p in enumerate(doc.paragraphs):
            if p.text.strip().startswith("Практическая значимость работы заключается"):
                next_p = insert_paragraph_after(p, style="Normal")
                set_text(
                    next_p,
                    "Оформление пояснительной записки, списка источников, постановки требований и материалов проверки выполнено с учетом стандартов по отчетной, библиографической и программной документации, а также локальных положений о ВКР и проверке оригинальности [1; 2; 3; 4; 5; 6; 7; 8; 9; 10; 32].",
                )
                inserted = True
                break
    if not inserted:
        raise ValueError("Could not insert normative citation paragraph")

    targets = [
        ("При проектировании системы была выбрана архитектура", "[11; 12; 13; 24; 25; 26; 27]"),
        ("Разрабатываемая система должна обеспечить единый интерфейс", "[31]"),
        ("Мобильное приложение разработано для платформы Android", "[28; 29; 30]"),
        ("Пользовательский интерфейс реализован с использованием XML-разметки", "[15]"),
        ("Для сетевого взаимодействия подготовлены DTO-модели", "[16; 17]"),
        ("Дополнительно выполняется сборка debug-версии приложения", "[18; 19]"),
        ("Серверная часть реализована на Ktor", "[20; 21; 22]"),
        ("С точки зрения безопасности текущая реализация является учебным прототипом", "[23]"),
    ]
    for prefix, citation in targets:
        for p in doc.paragraphs:
            if p.text.strip().startswith(prefix):
                append_once(p, citation)
                break


def apply_sources(doc):
    source_idx = first_index(doc, lambda p: p.text.strip() == "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ")
    app_idx = first_index(doc, lambda p: p.text.strip().startswith("ПРИЛОЖЕНИЕ"))
    source_paragraphs = list(doc.paragraphs[source_idx + 1 : app_idx])
    app_p = doc.paragraphs[app_idx]
    for p in source_paragraphs:
        delete_paragraph(p)
    for source in SOURCES:
        p = insert_paragraph_before(app_p, style="Normal")
        set_text(p, source, size=14, first_indent=False)
        p.paragraph_format.left_indent = Cm(0)
        p.paragraph_format.first_line_indent = Cm(0)


def add_antiplagiat_appendix(doc):
    existing = any("Справка о результатах проверки текста ВКР" in p.text for p in doc.paragraphs)
    if existing:
        return
    last = doc.paragraphs[-1]
    p = insert_paragraph_after(last, style="Heading 1")
    set_text(p, "ПРИЛОЖЕНИЕ Г", bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, first_indent=False, line_spacing=1.0)
    p2 = insert_paragraph_after(p, style="Normal")
    set_text(
        p2,
        "Справка о результатах проверки текста ВКР на наличие заимствований",
        align=WD_ALIGN_PARAGRAPH.CENTER,
        first_indent=False,
        line_spacing=1.0,
    )
    p3 = insert_paragraph_after(p2, style="Normal")
    set_text(
        p3,
        "После прохождения нормоконтроля в данное приложение включается справка системы «Антиплагиат» с указанием процента оригинальности и QR-кодом со ссылкой на результаты проверки. До формирования официальной справки данный лист используется как место для вставки документа, предусмотренного положением о проверке ВКР.",
    )


def ensure_break_before(doc, paragraph):
    idx = None
    for current_idx, current in enumerate(doc.paragraphs):
        if current._p is paragraph._p:
            idx = current_idx
            break
    if idx is None:
        return
    if idx > 0 and has_page_break(doc.paragraphs[idx - 1]):
        return
    if has_page_break(paragraph):
        return
    p = insert_paragraph_before(paragraph, style="Normal")
    p.add_run().add_break(WD_BREAK.PAGE)


def apply_page_breaks(doc):
    headings = {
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
    }
    for p in list(doc.paragraphs):
        if p.text.strip() in headings:
            ensure_break_before(doc, p)


def cleanup_formatting(doc):
    for p in doc.paragraphs:
        text = p.text.strip()
        if text.startswith("Таблица "):
            p.style = "Normal"
            for run in p.runs:
                run.font.bold = False
                set_run_font(run, size=14, bold=False)
            p.alignment = WD_ALIGN_PARAGRAPH.LEFT
            p.paragraph_format.first_line_indent = Cm(0)
        elif text.startswith("Рисунок "):
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p.paragraph_format.first_line_indent = Cm(0)
            for run in p.runs:
                set_run_font(run, size=14, bold=False)


def main():
    if not DOCX.exists():
        raise FileNotFoundError(DOCX)
    if not BACKUP.exists():
        shutil.copy2(DOCX, BACKUP)

    doc = Document(DOCX)
    apply_title_page(doc)
    apply_page_setup(doc)
    apply_tasks(doc)
    apply_headings(doc)
    apply_citations(doc)
    apply_sources(doc)
    add_antiplagiat_appendix(doc)
    apply_page_breaks(doc)
    cleanup_formatting(doc)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
