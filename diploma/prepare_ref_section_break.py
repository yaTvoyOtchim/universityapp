from pathlib import Path

from docx import Document


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


def has_page_break(paragraph):
    return bool(paragraph._p.xpath(".//w:br[@w:type='page']"))


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def main():
    doc = Document(DOCX)
    toc_idx = next(i for i, p in enumerate(doc.paragraphs) if p.text.strip() == "ОГЛАВЛЕНИЕ")
    prev = doc.paragraphs[toc_idx - 1]
    if not prev.text.strip() and has_page_break(prev):
        delete_paragraph(prev)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
