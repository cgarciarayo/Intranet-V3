package es.futurespace.intranet.email.templates.tags;

import es.futurespace.intranet.utils.enums.HtmlFileEnum;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class MailTagBuilder {

    private static final Pattern p = Pattern.compile("%(\\w+)%");
    final Map<String, String> tags = new HashMap<>();

    @Getter
    private final HtmlFileEnum htmlFileEnum;

    protected MailTagBuilder(HtmlFileEnum htmlFileEnum) {
        this.htmlFileEnum = htmlFileEnum;
    }

    public String replaceTags(String text) {
        Matcher m = p.matcher(text);
        boolean result = m.find();
        if (result) {
            StringBuilder sb = new StringBuilder();
            do {
                m.appendReplacement(sb, (tags.getOrDefault(m.group(0), "")));
                result = m.find();
            } while (result);
            m.appendTail(sb);
            text = sb.toString();
        }
        return text;
    }

    public Map<String, String> getMap()
    {
        return tags;
    }

}
