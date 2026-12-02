// SysML v2 SDK, Java: editing a model.
//
// Compile and run from the repository root (JDK 21 or newer, no build tool needed):
//
//     javac --enable-preview --release 21 -d java/out $(find java/src -name '*.java')
//     javac --enable-preview --release 21 -cp java/out -d examples/java/out examples/java/EditModel.java
//     java --enable-preview -cp java/out:examples/java/out EditModel --library <sysml.library>   (; instead of : on Windows)
//     java --enable-preview -cp java/out:examples/java/out EditModel --pilot    edits through the Pilot Implementation
//
// The model is a string, read through the SysML Toolkit (the binding library: build abi/ first, or point
// SYSMLV2_ABI at it) with the standard library, which writes every change into the model's text; the
// commit's report carries the text edits, and the program applies them to the string. The standard library is
// the directory --library names, else the one the release's jar carries (StandardLibrary.directory()); the
// SysML Toolkit needs it to know the features a definition inherits. With --pilot the Pilot Implementation,
// which reads with its own standard library, changes its model in memory: the report has no text edits. The
// preview flags are for JDK 21; on JDK 22 or newer the foreign function API is final and they go away.

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.openmbee.sysml.Backend;
import org.openmbee.sysml.Cleanup;
import org.openmbee.sysml.Edit;
import org.openmbee.sysml.EditReport;
import org.openmbee.sysml.Element;
import org.openmbee.sysml.Finding;
import org.openmbee.sysml.Model;
import org.openmbee.sysml.PilotBackend;
import org.openmbee.sysml.RefusedException;
import org.openmbee.sysml.StandardLibrary;
import org.openmbee.sysml.TextEdit;
import org.openmbee.sysml.ToolkitBackend;
import org.openmbee.sysml.classes.Feature;
import org.openmbee.sysml.classes.PartDefinition;
import org.openmbee.sysml.classes.PartUsage;

public class EditModel {
    static final String FILE = "garage.sysml";
    static final String TEXT = """
        package Garage {
            attribute def Mass;
            part def Engine;
            part def Car {
                attribute mass : Mass;
                part engine : Engine;
                part trailerHitch;
            }
            part myCar : Car {
                attribute :>> mass = 1200;
            }
        }
        """;

    public static void main(String[] args) throws Exception {
        List<String> options = List.of(args);
        boolean pilot = options.contains("--pilot");
        int at = options.indexOf("--library");
        Backend backend = pilot
            ? PilotBackend.openSources(Map.of(FILE, TEXT))
            : ToolkitBackend.open(ToolkitBackend.library(), List.of(), Map.of(FILE, TEXT),
                at >= 0 ? options.get(at + 1) : StandardLibrary.directory().toString());
        try (AutoCloseable closing = (AutoCloseable) backend) {
            Model model = new Model(backend);
            PartDefinition car = (PartDefinition) model.resolve("Garage::Car");
            PartDefinition engine = (PartDefinition) model.resolve("Garage::Engine");
            PartUsage myCar = (PartUsage) model.resolve("Garage::myCar");
            Feature mass = (Feature) model.resolve("Garage::Car::mass");

            // 1. Open an edit and collect changes: nothing changes until the commit.
            Edit edit = model.edit();
            edit.createValue(myCar, mass, 1350);                 // myCar's mass: its redefining member's value
            engine.setDeclaredName("Motor");                     // a setter, into the open edit; references follow
            PartUsage spare = edit.createMember(car, PartUsage.class, Map.of("declaredName", "spareWheel"));
            edit.remove(model.resolve("Garage::Car::trailerHitch"), Cleanup::removeReferringMember);

            // 2. check() says what the commit would do, without changing the model; commit() does it.
            EditReport preview = edit.check();
            System.out.println("the commit would make " + preview.textEdits().size() + " text edits");
            EditReport report = edit.commit();

            // 3. The report: text edits, the elements created, the ids of those removed, findings, moved references.
            for (TextEdit t : report.textEdits())
                System.out.println("text edit in " + t.file() + " [" + t.start() + ", " + t.end() + "): "
                    + t.text().replace("\n", "\\n"));
            System.out.println("created: " + report.created().stream().map(Element::$metaclass).toList());
            System.out.println("removed: " + report.removed().size() + " elements");
            for (Finding f : report.findings()) System.out.println("finding: " + f.rule() + ": " + f.message());
            System.out.println("moved: " + report.moved().size() + " references");

            // 4. The elements held before the commit are the same elements; the new one is readable now.
            System.out.println(engine.getDeclaredName() + " " + spare.getQualifiedName() + " "
                + myCar.findAttribute("mass").findValue().findLiteral(Long.class));

            // 5. Apply the text edits to the text, the last offset first (UTF-8 byte offsets into the text before
            //    the commit). The Pilot Implementation writes none: its model changed in memory only.
            byte[] text = TEXT.getBytes(StandardCharsets.UTF_8);
            List<TextEdit> edits = report.textEdits().stream().filter(t -> t.file().equals(FILE))
                .sorted(Comparator.comparingLong(TextEdit::start).reversed()).toList();
            for (TextEdit t : edits) {
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                out.write(text, 0, (int) t.start());
                out.writeBytes(t.text().getBytes(StandardCharsets.UTF_8));
                out.write(text, (int) t.end(), text.length - (int) t.end());
                text = out.toByteArray();
            }
            System.out.println("\n" + new String(text, StandardCharsets.UTF_8));

            // 6. A change the contract does not allow is refused; the lambda form aborts the edit.
            try {
                model.edit(e -> car.setDeclaredName("Motor"));   // a name another member has
            } catch (RefusedException refusal) {
                System.out.println("refused: " + refusal.getMessage());
            }
        }
    }
}
