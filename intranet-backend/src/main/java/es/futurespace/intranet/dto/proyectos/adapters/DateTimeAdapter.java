package es.futurespace.intranet.dto.proyectos.adapters;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateTimeAdapter extends TypeAdapter<Date> {

    // date format
    private static final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ssZ";
    private final Logger logger = LogManager.getLogger(DateTimeAdapter.class);

    @Override
    public void write(JsonWriter out, Date value) throws IOException {
        if (value == null) {
            out.nullValue();
        } else {
            out.value(value.getTime() / 1000);
        }
    }

    @Override
    public Date read(JsonReader in) throws IOException {
        logger.debug("DateTimeAdapter - read ");
        try {
            if (in != null && in.hasNext()) {
                if (in.peek() == JsonToken.BEGIN_OBJECT || in.peek() == JsonToken.BEGIN_ARRAY || in.peek() == JsonToken.END_OBJECT || in.peek() == JsonToken.END_ARRAY || in.peek() == JsonToken.NULL) {
                    in.skipValue();
                } else {
                    logger.debug(in.peek().toString());
                    switch (in.peek()) {
                        case NUMBER:
                            Long auxLong = in.nextLong();
                            logger.debug("Parser Fecha: " + auxLong);
                            Date date3 = new Date(auxLong);
                            logger.debug(date3);
                            return date3;
                        case NAME:
                            String auxName = in.nextName();
                            logger.debug("Parser Fecha: " + auxName);
                            Date date2 = new SimpleDateFormat(DATE_FORMAT).parse(auxName);
                            logger.debug(date2);
                            return date2;
                        case STRING:
                            String auxString = in.nextString();
                            logger.debug("Parser Fecha: " + auxString);
                            Date date1 = new SimpleDateFormat(DATE_FORMAT).parse(auxString);
                            logger.debug(date1);
                            return date1;
                        case NULL:
                            in.skipValue();
                            break;
                        default:
                            logger.debug("Skip Value");
                            in.skipValue();
                            return null;
                    }
                }
            }
        } catch (Exception e) {
            logger.info("DateTimeAdapter - Error Deserializando datos");
            logger.error(e.getMessage());
        }
        // otherwise, return null
        return null;
    }
}
