package org.delcom.ifs25049springbootdietworkouttracker.domain.port;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ScannedFoodItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ScanException;

import java.util.List;

/** Port pemindai foto makanan; implementasinya berada di layer adapter. */
public interface IFoodScanner {

    /** Apakah pemindai siap dipakai (misalnya kunci API sudah diisi). */
    boolean isAvailable();

    /** Mengenali item makanan pada foto dan memperkirakan kalorinya. */
    List<ScannedFoodItem> scan(byte[] image, String mimeType) throws ScanException;
}
