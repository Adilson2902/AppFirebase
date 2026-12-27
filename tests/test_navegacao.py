"""Execute com python3 tests/test_navegacao.py, sem dispositivo ou Firebase."""
import re
import unittest
from pathlib import Path
from xml.etree import ElementTree as ET

ROOT = Path(__file__).resolve().parents[1] / "app/src/main"
ANDROID = "{http://schemas.android.com/apk/res/android}"
EMPRESAS = "DataBase_Lista_Empresa.DatabaseListaEmpresaActivity"
FUNCIONARIOS = "database_lista_funcionario.DatabaseListaFuncionarioActivity"


def source(name):
    return (ROOT / "java" / (name.replace(".", "/") + ".java")).read_text(encoding="utf-8")


class NavigationTest(unittest.TestCase):
    def test_manifest(self):
        app = ET.parse(ROOT / "AndroidManifest.xml").getroot().find("application")
        activities = {entry.get(ANDROID + "name"): entry for entry in app.findall("activity")}
        for name in (EMPRESAS, FUNCIONARIOS):
            self.assertEqual(activities[name].get(ANDROID + "exported"), "false")
            self.assertIn("class " + name.split(".")[-1], source(name))
        provider = app.find("provider")
        self.assertEqual(provider.get(ANDROID + "authorities"), "com.example.firebasecurso2.fileprovider")
        paths = ET.parse(ROOT / "res/xml/provider.xml").getroot()
        self.assertEqual(paths.find("cache-path").get("path"), "relatorios/")

    def test_company_navigation(self):
        menu = source("com.example.firebasecurso2.MainActivity")
        self.assertRegex(menu, r"case\s+R.id.Cardview_Empresas:\s+startActivity\(new Intent\(this, DatabaseListaEmpresaActivity.class")
        companies = source(EMPRESAS)
        self.assertIn("DatabaseListaFuncionarioActivity.class", companies)
        self.assertIn('putExtra("empresa", empresa)', companies)
        self.assertIn('getParcelableExtra("empresa")', source(FUNCIONARIOS))
        self.assertIn('removeEventListener(this)', companies)

    def test_resources(self):
        ids = set()
        for folder in ("layout", "menu"):
            for path in (ROOT / "res" / folder).glob("*.xml"):
                xml = ET.parse(path)
                for node in xml.iter():
                    self.assertFalse(node.tag.startswith("android.support."))
                    identifier = node.get(ANDROID + "id", "")
                    if identifier.startswith("@+id/"):
                        ids.add(identifier.split("/")[1])
        strings = {s.get("name") for s in ET.parse(ROOT / "res/values/strings.xml").getroot()}
        for folder in ("DataBase_Lista_Empresa", "database_lista_funcionario"):
            for file in (ROOT / "java" / folder).glob("*.java"):
                code = file.read_text(encoding="utf-8")
                self.assertNotIn("import android.support.", code)
                self.assertNotIn("com.example.mac.", code)
                for kind, key in re.findall(r"(?<!android\.)R\.(id|string|layout|menu|drawable)\.(\w+)", code):
                    if kind == "id":
                        self.assertIn(key, ids)
                    elif kind == "string":
                        self.assertIn(key, strings)
                    else:
                        self.assertTrue(list((ROOT / "res" / kind).glob(key + ".*")), key)


if __name__ == "__main__":
    unittest.main()
