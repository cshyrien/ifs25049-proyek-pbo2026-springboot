package org.delcom.ifs25049springbootdietworkouttracker.domain.exception;

/** Pemindaian foto makanan gagal atau belum dikonfigurasi. */
public class ScanException extends DomainException {
    public ScanException(String message) {
        super(message);
    }

    public ScanException(String message, Throwable cause) {
        super(message, cause);
    }
}
