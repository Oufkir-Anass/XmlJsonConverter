// =====================================
// CONFIGURATION
// =====================================

// Relative au context root de l'application WildFly
const API_BASE = "api/converter";

let currentMode = "xml-to-json";

// =====================================
// CHANGE CONVERSION MODE
// =====================================

function setMode(mode) {

    currentMode = mode;

    const inputTitle = document.getElementById("inputTitle");
    const outputTitle = document.getElementById("outputTitle");
    const inputData = document.getElementById("inputData");

    const xmlBtn = document.getElementById("xmlToJsonBtn");
    const jsonBtn = document.getElementById("jsonToXmlBtn");

    if (mode === "xml-to-json") {

        inputTitle.textContent = "XML Input";
        outputTitle.textContent = "JSON Output";

        inputData.placeholder = "Paste your XML here...";

        xmlBtn.classList.add("active");
        jsonBtn.classList.remove("active");

    } else {

        inputTitle.textContent = "JSON Input";
        outputTitle.textContent = "XML Output";

        inputData.placeholder = "Paste your JSON here...";

        jsonBtn.classList.add("active");
        xmlBtn.classList.remove("active");
    }

    clearInput();
    clearOutput();

    showResult("Ready for conversion.", "info");
}

// =====================================
// CONVERT DATA
// =====================================

async function convertData() {

    const input = document.getElementById("inputData").value.trim();
    const output = document.getElementById("outputData");

    if (input === "") {
        showResult("Please enter some data first.", "error");
        return;
    }

    try {

        showResult("Conversion in progress...", "info");

        let endpoint;
        let contentType;

        if (currentMode === "xml-to-json") {

            endpoint = API_BASE + "/xml-to-json";
            contentType = "application/xml";

        } else {

            endpoint = API_BASE + "/json-to-xml";
            contentType = "application/json";
        }

        const response = await fetch(endpoint, {
            method: "POST",
            headers: {
                "Content-Type": contentType,
                "Accept": currentMode === "xml-to-json"
                    ? "application/json"
                    : "application/xml"
            },
            body: input
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result || "Conversion failed.");
        }

        if (result.trim().startsWith("<error>")) {
            throw new Error(result);
        }

        if (currentMode === "xml-to-json") {

            // Vérifier et formater le JSON reçu
            const json = JSON.parse(result);

            output.value = JSON.stringify(json, null, 4);

        } else {

            output.value = formatXml(result);
        }

        showResult("Conversion completed successfully!", "success");

    } catch (error) {

        output.value = "";

        showResult("Error: " + error.message, "error");

    }
}

// =====================================
// VALIDATE XML WITH XSD
// =====================================

async function validateXML() {

    const input = document.getElementById("inputData").value.trim();

    if (currentMode !== "xml-to-json") {
        showResult("Switch to XML → JSON mode to validate XML.", "error");
        return;
    }

    if (input === "") {
        showResult("Please enter XML data first.", "error");
        return;
    }

    try {

        showResult("Validating XML with XSD...", "info");

        const response = await fetch(API_BASE + "/validate", {
            method: "POST",
            headers: {
                "Content-Type": "application/xml",
                "Accept": "application/json"
            },
            body: input
        });

        const result = await response.json();

        if (result.valid === true) {

            showResult("XML is valid according to XSD!", "success");

        } else {

            showResult(
                result.message || "XML validation failed.",
                "error"
            );
        }

    } catch (error) {

        showResult("Validation error: " + error.message, "error");

    }
}

// =====================================
// FORMAT XML
// =====================================

function formatXml(xml) {

    const formatted = xml.replace(/>\s*</g, "><")
        .replace(/></g, ">\n<");

    const lines = formatted.split("\n");

    let indent = 0;
    let result = [];

    lines.forEach(line => {

        line = line.trim();

        if (line.match(/^<\/[^>]+>/)) {
            indent--;
        }

        result.push("    ".repeat(Math.max(0, indent)) + line);

        if (
            line.match(/^<[^!?/][^>]*[^/]>/) &&
            !line.match(/<\/[^>]+>$/)
        ) {
            indent++;
        }
    });

    return result.join("\n");
}

// =====================================
// LOAD EXAMPLE
// =====================================

function loadExample() {

    const input = document.getElementById("inputData");

    if (currentMode === "xml-to-json") {

        input.value =
            `<etudiants>
    <etudiant>
        <id>101</id>
        <nom>Anass</nom>
        <age>21</age>
        <filiere>IA</filiere>
    </etudiant>
    <etudiant>
        <id>102</id>
        <nom>Youssef</nom>
        <age>22</age>
        <filiere>Informatique</filiere>
    </etudiant>
</etudiants>`;

    } else {

        input.value =
            `{
    "etudiants": [
        {
            "id": 101,
            "nom": "Anass",
            "age": 21,
            "filiere": "IA"
        },
        {
            "id": 102,
            "nom": "Youssef",
            "age": 22,
            "filiere": "Informatique"
        }
    ]
}`;
    }

    clearOutput();

    showResult("Example loaded successfully.", "info");
}

// =====================================
// COPY OUTPUT
// =====================================

async function copyOutput() {

    const output = document.getElementById("outputData");

    if (output.value.trim() === "") {
        showResult("There is no output to copy.", "error");
        return;
    }

    try {

        await navigator.clipboard.writeText(output.value);

        showResult("Output copied to clipboard!", "success");

    } catch (error) {

        output.select();
        document.execCommand("copy");

        showResult("Output copied.", "success");
    }
}

// =====================================
// CLEAR INPUT
// =====================================

function clearInput() {

    document.getElementById("inputData").value = "";

}

// =====================================
// CLEAR OUTPUT
// =====================================

function clearOutput() {

    document.getElementById("outputData").value = "";

}

// =====================================
// DISPLAY RESULT MESSAGE
// =====================================

function showResult(message, type) {

    const result = document.getElementById("result");

    result.textContent = message;

    result.className = "result " + type;

}