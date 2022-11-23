package es.futurespace.intranet.dto.proyectos.adapters;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.sql.Date;
import java.text.SimpleDateFormat;

public class DateTimeAdapterSQL extends TypeAdapter<Date> {

    // date format
    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private final Logger logger = LogManager.getLogger(DateTimeAdapter.class);

    public void write(JsonWriter out, Date value) throws IOException {
        if (value == null) {
            out.nullValue();
        } else {
            out.value(value.getTime() / 1000);
        }
    }

    public Date read(JsonReader in) throws IOException {
        logger.debug("DateTimeAdapterSQL - read ");
        try {
            if (in != null && in.hasNext()) {
                if (in.peek() == JsonToken.BEGIN_OBJECT || in.peek() == JsonToken.BEGIN_ARRAY || in.peek() == JsonToken.END_OBJECT || in.peek() == JsonToken.END_ARRAY || in.peek() == JsonToken.NULL) {
                    in.skipValue();
                } else {
                    logger.info(in.peek().toString());
                    switch (in.peek()) {
                        case NUMBER:
                            Long auxLong = in.nextLong();
                            logger.debug("Parser Fecha: " + auxLong);
                            Date date1 = new Date(auxLong);
                            return date1;
                        case NAME:
                            String auxName = in.nextName();
                            logger.debug("Parser Fecha: " + auxName);
                            Date date2 = Date.valueOf(auxName);
                            return date2;
                        case STRING:
                            String auxString = in.nextString();
                            SimpleDateFormat format = new SimpleDateFormat(DATE_FORMAT);
                            java.util.Date parsed = format.parse(auxString);
                            logger.debug("Parser Fecha: " + auxString);
                            Date date3 = new Date(parsed.getTime());
                            return date3;
                        case NULL:
                            logger.debug("Skip Value");
                            in.skipValue();
                            break;
                        default:
                            in.skipValue();
                            return null;
                    }
                }
            }
        } catch (Exception e) {
            logger.info("DateTimeAdapterSQL - Error Deserializando datos");
            logger.error(e.getMessage());
        }
        return null;
    }
}
