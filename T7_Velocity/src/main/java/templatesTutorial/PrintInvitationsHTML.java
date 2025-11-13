package templatesTutorial;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

import java.beans.XMLDecoder;
import java.io.*;
import java.util.List;
import java.util.Properties;

public class PrintInvitationsHTML {

    public static void main(String[] args) {
        try {

            XMLDecoder decoder = new XMLDecoder(
                    new BufferedInputStream(
                            new FileInputStream("friends.xml")));
            List<Person> persons = (List<Person>) decoder.readObject();
            decoder.close();

            Properties velocityProperties = new Properties();
            velocityProperties.setProperty("resource.loader", "file");
            velocityProperties.setProperty("file.resource.loader.class",
                    "org.apache.velocity.runtime.resource.loader.FileResourceLoader");
            velocityProperties.setProperty("file.resource.loader.path", ".");

            VelocityEngine velocityEngine = new VelocityEngine();
            velocityEngine.init(velocityProperties);

            FileWriter writer = new FileWriter("invitations.html");
            BufferedWriter bufferedWriter = new BufferedWriter(writer);

            bufferedWriter.write("<html>\n<head>\n<title>Party Invitations</title>\n");
            bufferedWriter.write("<style>\n");
            bufferedWriter.write("body { font-family: Arial, sans-serif; }\n");
            bufferedWriter.write(".invitation { border: 1px solid #ccc; padding: 20px; margin: 20px; background-color: #f9f9f9; }\n");
            bufferedWriter.write(".address { font-weight: bold; margin-bottom: 10px; }\n");
            bufferedWriter.write(".salutation { color: #2c3e50; }\n");
            bufferedWriter.write("</style>\n</head>\n<body>\n");

            for (Person person : persons) {
                VelocityContext context = new VelocityContext();
                context.put("person", person);
                context.put("address", person.getAddress());

                String salutation = getSalutation(person.getGender());
                context.put("salutation", salutation);

                StringWriter templateWriter = new StringWriter();
                String templateContent = getHTMLTemplateContent();
                velocityEngine.evaluate(context, templateWriter, "HTMLInvitation", templateContent);

                bufferedWriter.write("<div class=\"invitation\">\n");
                bufferedWriter.write(templateWriter.toString());
                bufferedWriter.write("</div>\n<hr>\n");
            }

            bufferedWriter.write("</body>\n</html>");
            bufferedWriter.close();
            writer.close();

            System.out.println("HTML邀请函已成功生成到 invitations.html");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String getSalutation(Gender gender) {
        if (gender == Gender.FEMALE) {
            return "Ms.";
        } else {
            return "Mr.";
        }
    }

    private static String getHTMLTemplateContent() {
        return "<div class=\"address\">\n" +
                "To<br>\n" +
                "<span class=\"salutation\">$salutation</span> ${person.firstName} ${person.name}<br>\n" +
                "${address.number} ${address.street}<br>\n" +
                "${address.town}\n" +
                "</div>\n\n" +
                "Dear ${person.firstName},<br><br>\n\n" +
                "I would like to invite you to a party this Saturday, 8PM at my place.<br><br>\n\n" +
                "Cheers, me<br>\n";
    }
}
