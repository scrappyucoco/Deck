from pathlib import Path

from PIL import Image
from reportlab.lib.pagesizes import landscape, A3
from reportlab.pdfgen import canvas


uml_dir = Path(__file__).resolve().parent
diagram_names = [
    "01-overview",
    "02-model-engine",
    "03-equipment",
    "04-occurrences",
    "05-views",
    "06-full-project",
]

pdf_files = []
combined_path = uml_dir / "decked-out-uml-complete.pdf"
combined = canvas.Canvas(str(combined_path), pagesize=landscape(A3))
page_width, page_height = landscape(A3)
margin = 24
max_width = page_width - 2 * margin
max_height = page_height - 2 * margin

for name in diagram_names:
    png_path = uml_dir / f"{name}.png"
    pdf_path = uml_dir / f"{name}.pdf"
    image = Image.open(png_path)
    pdf = canvas.Canvas(str(pdf_path), pagesize=(page_width, page_height))
    scale = min(max_width / image.width, max_height / image.height)
    draw_width = image.width * scale
    draw_height = image.height * scale
    x = (page_width - draw_width) / 2
    y = (page_height - draw_height) / 2
    pdf.drawImage(str(png_path), x, y, width=draw_width, height=draw_height)
    pdf.save()

    combined.drawImage(str(png_path), x, y, width=draw_width, height=draw_height)
    combined.showPage()
    pdf_files.append(pdf_path)

combined.save()
print(combined_path)
