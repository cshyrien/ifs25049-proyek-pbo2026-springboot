package org.delcom.ifs25049springbootdietworkouttracker.adapter.ai;

import java.util.List;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.ScannedFoodItem;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ScanException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.port.IFoodScanner;

/** Pemindai pengganti saat kunci API belum diisi; pencatatan makanan manual tetap bisa dipakai. */
public class NoopFoodScanner implements IFoodScanner {

    @Override
    public boolean isAvailable() {
        return false;
    }

    @Override
    public List<ScannedFoodItem> scan(byte[] image, String mimeType) throws ScanException {
        throw new ScanException("Pemindaian foto belum dikonfigurasi. Isi ANTHROPIC_API_KEY pada file .env.");
    }
}
