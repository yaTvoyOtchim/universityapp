from pathlib import Path

from docx import Document
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt
from docx.text.paragraph import Paragraph


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


PARAGRAPHS = [
    "Практическое подключение базы данных начинается с подготовки отдельной схемы PostgreSQL. Для дипломного прототипа достаточно создать базу university_app, пользователя с ограниченными правами и набор таблиц, соответствующих уже описанным сущностям: users, groups, teacher_groups, schedule_items, grades, news, attendance_sessions и attendance_records. Первичные ключи должны быть стабильными, поскольку мобильное приложение передает идентификаторы занятий, студентов и сессий между экранами.",
    "Следующим шагом является вынесение SQL-структуры в миграции. Такой подход позволяет не создавать таблицы вручную каждый раз и уменьшает риск расхождения между локальным компьютером, тестовым стендом и будущим сервером университета. Минимальная миграция должна создать таблицы, ограничения внешних ключей, уникальный индекс для пары attendance_session_id и student_id, а также справочные значения ролей и статусов посещаемости.",
    "Серверная часть должна получать параметры подключения не из исходного кода, а из переменных окружения. В конфигурацию целесообразно вынести адрес базы данных, имя пользователя, пароль, порт backend, секрет JWT и признак заполнения демонстрационными данными. Это позволит запускать одну и ту же сборку в учебном, тестовом и промышленном режиме без изменения Kotlin-кода.",
    "В Ktor необходимо настроить модуль сериализации JSON, пул подключений к PostgreSQL, маршруты авторизации и защищенные маршруты учебных данных. Репозитории backend должны повторять интерфейсную логику мобильного приложения: получать профиль, расписание, оценки, новости, открывать сессию посещаемости, фиксировать статус, закрывать сессию и формировать сводку по группе.",
    "Для Android-приложения подключение backend сводится к замене источника данных. При локальной демонстрации используется in-memory реализация, а при серверном режиме включается RemoteDataSource на базе Retrofit. В Gradle или конфигурационном файле достаточно задать флаг useRemoteData и базовый адрес API. Для Android Emulator адрес локального backend указывается как http://10.0.2.2:8080, а для физического устройства - как IP-адрес компьютера в одной сети.",
    "Перед включением удаленного режима требуется проверить совместимость DTO. Поля AttendanceSessionDto, AttendanceRecordDto, AttendanceSummaryDto, GroupAttendanceSummaryDto и QrIdentityPayloadDto должны совпадать с JSON-контрактом backend по именам, типам и допустимым значениям. Ошибка в одном поле приведет не к проблеме интерфейса, а к сбою обмена данными, поэтому DTO-слой выделен отдельно от доменных моделей.",
    "Отдельно проверяется авторизация. После успешного входа backend возвращает JWT, а мобильное приложение добавляет его в заголовок последующих запросов. Сервер не должен доверять роли, переданной клиентом: роль и принадлежность к группе определяются по токену и данным пользователя в базе. Это особенно важно для маршрутов посещаемости, где преподаватель может работать только с закрепленными группами.",
    "Для первичного заполнения базы можно использовать seed-скрипт. В него входят тестовые группы, студенты, преподаватели, расписание, несколько оценок и новостей. Демонстрационные пароли в таком сценарии допустимы только на этапе защиты и должны быть заменены хэшами при реальном внедрении. Такой порядок позволяет показать систему на защите без ручного ввода большого объема данных.",
    "После запуска backend выполняется проверка ключевых сценариев: вход студента, вход преподавателя, получение профиля, получение расписания, открытие сессии посещаемости, отметка студента, закрытие сессии, построение истории и групповой сводки. Если каждый сценарий проходит через API, мобильное приложение фактически перестает зависеть от демонстрационного хранилища.",
    "Таким образом, переход к базе данных не требует переработки экранов. Основная работа сосредоточена на серверных репозиториях, миграциях, настройке авторизации и проверке DTO-контрактов. Именно поэтому в работе сохранен интерфейс AttendanceRepository и разделение моделей на доменные структуры и объекты обмена.",
]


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


def insert_paragraph_before(paragraph, style=None):
    new_p = OxmlElement("w:p")
    paragraph._p.addprevious(new_p)
    new_para = Paragraph(new_p, paragraph._parent)
    if style:
        new_para.style = style
    return new_para


def main():
    doc = Document(DOCX)
    intro_idx = next(
        (i for i, p in enumerate(doc.paragraphs) if p.style.name.startswith("Heading") and p.text.strip() == "ВВЕДЕНИЕ"),
        None,
    )
    if intro_idx is not None:
        for paragraph in list(doc.paragraphs[:intro_idx]):
            if paragraph.text.strip().startswith(tuple(PARAGRAPHS)):
                element = paragraph._element
                element.getparent().remove(element)
                paragraph._p = paragraph._element = None

    body_has_block = False
    body_start = intro_idx or 0
    for p in doc.paragraphs[body_start:]:
        if "Практическое подключение базы данных начинается" in p.text:
            body_has_block = True
            break
    if body_has_block:
        doc.save(DOCX)
        print(DOCX)
        return

    marker = None
    for p in doc.paragraphs:
        if p.style.name.startswith("Heading") and p.text.strip().startswith("3.7.4 Организационный эффект"):
            marker = p
            break
    if marker is None:
        raise RuntimeError("Target heading was not found")

    for text in PARAGRAPHS:
        p = insert_paragraph_before(marker, style="Normal")
        set_text(p, text)

    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
