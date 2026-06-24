from pathlib import Path
import re

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.shared import Cm, Pt


DOCX = Path(r"C:\Users\sigma52\Desktop\VKR_Yakimenko\дипломная записка Якименко Н.Д. ИТУ-23_formatted.docx")


def set_text(p, text):
    if p.runs:
        p.runs[0].text = text
        for run in p.runs[1:]:
            run.text = ""
    else:
        p.add_run(text)


def main():
    doc = Document(DOCX)

    for p in doc.paragraphs:
        t = " ".join(p.text.split())
        if t == "2 ПРОЕКТИРОВАНИЕ ЦИФРОВОЙ АВТОМАТИЗИРОВАННОЙ СИСТЕМЫ":
            p.style = doc.styles["Heading 1"]
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p.paragraph_format.first_line_indent = Cm(0)
            p.paragraph_format.space_before = Pt(0)
            p.paragraph_format.space_after = Pt(0)
            p.paragraph_format.line_spacing = 1.5
            for r in p.runs:
                r.bold = True

        if "Для сетевого взаимодействия подготовлены DTO-модели" in t:
            new = (
                "Для сетевого взаимодействия подготовлены DTO-модели и интерфейс API на базе Retrofit [5]. "
                "Это позволяет заранее определить структуру будущего обмена данными с сервером. "
                "Для генерации QR-кодов используется библиотека ZXing [6], позволяющая сформировать "
                "QR-представление профиля пользователя."
            )
            set_text(p, new)

        if "Дополнительно выполняется сборка debug-версии приложения" in t:
            new = (
                "Unit-тесты выполняются на JUnit [7]. Дополнительно выполняется сборка debug-версии "
                "приложения. Это позволяет проверить генерацию ресурсов, ViewBinding, навигацию, "
                "компиляцию Kotlin-кода и совместимость XML-разметки с используемыми компонентами [8]."
            )
            set_text(p, new)

        if "Серверная часть реализована на Ktor" in t and "PostgreSQL" in t:
            new = (
                "Серверная часть реализована на Ktor [9] и использует PostgreSQL в качестве постоянного "
                "хранилища [10]. При запуске создаются таблицы пользователей, прав, закрепленных групп, "
                "новостей, расписания, оценок, сессий посещаемости и записей посещаемости. Это делает "
                "серверный контур достаточно полным для демонстрации."
            )
            set_text(p, new)

    in_refs = False
    for p in doc.paragraphs:
        t = " ".join(p.text.split())
        if t == "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ":
            in_refs = True
            continue
        if in_refs and t.startswith("ПРИЛОЖЕНИЕ"):
            break
        if in_refs and re.match(r"^\d+\.\s+", t):
            p.paragraph_format.first_line_indent = Cm(0)
            p.paragraph_format.left_indent = Cm(0)

    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
