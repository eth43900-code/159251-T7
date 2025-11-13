package templatesTutorial;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.apache.velocity.app.VelocityEngine;

import java.beans.XMLDecoder;
import java.io.*;
import java.util.List;
import java.util.Properties;

public class PrintInvitations {

    public static void main(String[] args) {
        try {
            // 1. 读取friends.xml数据
            XMLDecoder decoder = new XMLDecoder(
                    new BufferedInputStream(
                            new FileInputStream("friends.xml")));
            List<Person> persons = (List<Person>) decoder.readObject();
            decoder.close();

            // 2. 配置Velocity引擎
            Properties velocityProperties = new Properties();
            velocityProperties.setProperty("resource.loader", "file");
            velocityProperties.setProperty("file.resource.loader.class",
                    "org.apache.velocity.runtime.resource.loader.FileResourceLoader");
            velocityProperties.setProperty("file.resource.loader.path", ".");

            VelocityEngine velocityEngine = new VelocityEngine();
            velocityEngine.init(velocityProperties);

            // 3. 创建输出文件
            FileWriter writer = new FileWriter("invitations.txt");
            BufferedWriter bufferedWriter = new BufferedWriter(writer);

            // 4. 为每个人生成邀请函
            for (Person person : persons) {
                VelocityContext context = new VelocityContext();
                context.put("person", person);
                context.put("address", person.getAddress());

                // 根据性别添加称呼
                String salutation = getSalutation(person.getGender());
                context.put("salutation", salutation);

                // 处理模板
                StringWriter templateWriter = new StringWriter();
                String templateContent = getTemplateContent(salutation);
                velocityEngine.evaluate(context, templateWriter, "Invitation", templateContent);

                // 写入文件
                bufferedWriter.write(templateWriter.toString());
                bufferedWriter.write("\n---\n\n");
            }

            bufferedWriter.close();
            writer.close();

            System.out.println("邀请函已成功生成到 invitations.txt");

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

    private static String getTemplateContent(String salutation) {
        return "To\n" +
                salutation + " ${person.firstName} ${person.name}\n" +
                "${address.number} ${address.street}\n" +
                "${address.town}\n\n" +
                "Dear ${person.firstName},\n\n" +
                "I would like to invite you to a party this Saturday, 8PM at my place.\n\n" +
                "Cheers, me\n";
    }
}