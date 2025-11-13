package templatesTutorial;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

import java.beans.XMLDecoder;
import java.io.*;
import java.util.List;
import java.util.Properties;

public class PrintInvitationsWithTemplate {

    public static void main(String[] args) {
        try {

            XMLDecoder decoder = new XMLDecoder(
                    new BufferedInputStream(
                            new FileInputStream("friends.xml")));
            List<Person> persons = (List<Person>) decoder.readObject();
            decoder.close();

            VelocityEngine velocityEngine = new VelocityEngine();
            velocityEngine.init();

            Template template = velocityEngine.getTemplate("invitation_template.vm");

            FileWriter writer = new FileWriter("invitations_template.txt");
            BufferedWriter bufferedWriter = new BufferedWriter(writer);

            for (Person person : persons) {
                VelocityContext context = new VelocityContext();
                context.put("person", person);
                context.put("address", person.getAddress());

                String salutation = getSalutation(person.getGender());
                context.put("salutation", salutation);

                StringWriter result = new StringWriter();
                template.merge(context, result);

                bufferedWriter.write(result.toString());
                bufferedWriter.write("\n---\n\n");
            }

            bufferedWriter.close();
            writer.close();

            System.out.println("使用模板的邀请函已成功生成到 invitations_template.txt");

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
}
