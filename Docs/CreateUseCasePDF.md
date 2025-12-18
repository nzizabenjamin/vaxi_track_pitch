# Instructions to Create Use Case Diagram PDF

## Option 1: Using PlantUML Online (Recommended)

1. Go to http://www.plantuml.com/plantuml/uml/
2. Open the file `Docs/UseCaseDiagram_Detailed.puml`
3. Copy the entire content
4. Paste it into the PlantUML online editor
5. Click "Submit" to generate the diagram
6. Click "Download PNG" or "Download SVG"
7. Convert to PDF using:
   - Online converter: https://convertio.co/png-pdf/ or https://cloudconvert.com/svg-to-pdf
   - Or use a PDF printer to print the image to PDF

## Option 2: Using PlantUML Command Line

If you have PlantUML installed:

```bash
# Install PlantUML (requires Java)
# Download from: http://plantuml.com/download

# Generate PNG
java -jar plantuml.jar -tpng Docs/UseCaseDiagram_Detailed.puml

# Generate PDF directly
java -jar plantuml.jar -tpdf Docs/UseCaseDiagram_Detailed.puml
```

## Option 3: Using Draw.io (diagrams.net)

1. Go to https://app.diagrams.net/
2. Create a new diagram
3. Use the PlantUML file as reference to recreate the diagram
4. Export as PDF: File > Export as > PDF

## Option 4: Using VS Code Extension

1. Install "PlantUML" extension in VS Code
2. Open `Docs/UseCaseDiagram_Detailed.puml`
3. Press `Alt+D` or right-click and select "Preview PlantUML Diagram"
4. Right-click on the preview and select "Export Current Diagram"
5. Choose PDF format

## Option 5: Using Online PlantUML to PDF Services

1. Go to https://www.planttext.com/
2. Paste the PlantUML code
3. Click "Generate"
4. Download as PDF

## Quick Reference

The use case diagram includes:
- **4 Actors**: System Admin, CHW, Parent/Guardian, Health Officer
- **7 Packages**: Authentication, Child Management, Immunization, Scheduling, Communication, Reporting, System Administration
- **40+ Use Cases**: Covering all system functionalities
- **Relationships**: Include and extend relationships between use cases



