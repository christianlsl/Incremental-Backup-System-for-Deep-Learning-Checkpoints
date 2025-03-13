package org.chris.common.exception;

import com.google.common.base.Strings;
import lombok.Getter;
import org.chris.common.errorcode.IErrorCode;

import java.util.Optional;


@Getter
public abstract class AbstractException extends RuntimeException {

    public final String errorCode;

    public final String errorMessage;

    public AbstractException(String message, Throwable throwable, IErrorCode errorCode) {
        super(message, throwable);
        this.errorCode = errorCode.code();
        this.errorMessage = Optional.ofNullable(Strings.emptyToNull(message)).orElse(errorCode.message());
    }
}
