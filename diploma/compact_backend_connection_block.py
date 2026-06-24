from pathlib import Path

from docx import Document


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


REMOVE_STARTS = (
    "В Ktor необходимо настроить модуль сериализации JSON",
    "Перед включением удаленного режима требуется проверить совместимость DTO",
    "Для первичного заполнения базы можно использовать seed-скрипт",
    "После запуска backend выполняется проверка ключевых сценариев",
    "Таким образом, переход к базе данных не требует переработки экранов",
)


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def main():
    doc = Document(DOCX)
    for paragraph in list(doc.paragraphs):
        if paragraph.text.strip().startswith(REMOVE_STARTS):
            delete_paragraph(paragraph)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
