from pathlib import Path

from docx import Document


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


STARTS = (
    "Тестирование авторизации проверяет не только правильный пароль",
    "Для расписания проверяется переключение группы преподавателем",
    "Новостной модуль проверяется через сценарий пользователя",
    "Тесты оценок охватывают добавление, изменение и удаление записи",
    "Для процента посещаемости проверяются разные статусы",
    "Оценка риска проверяется отдельно от расчета процента",
    "Создание attendance session тестируется как отдельная операция",
    "Повторная отметка студента проверяется на отсутствие дублей",
)


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def main():
    doc = Document(DOCX)
    for paragraph in list(doc.paragraphs):
        text = paragraph.text.strip()
        if text.startswith(STARTS):
            delete_paragraph(paragraph)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
