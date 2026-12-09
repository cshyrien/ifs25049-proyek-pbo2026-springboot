package org.delcom.ifs25049springbootdietworkouttracker.adapter.ai;

import java.io.IOException;
import java.util.Map;

/** Pengiriman HTTP POST yang dapat diganti pada pengujian. */
public interface HttpTransport {

    /** Respons HTTP: kode status dan isi. */
    record Response(int status, String body) {
    }

    Response post(String url, Map<String, String> headers, String body) throws IOException, InterruptedException;
}
