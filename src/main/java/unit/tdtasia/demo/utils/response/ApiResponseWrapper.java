package unit.tdtasia.demo.utils.response;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import unit.tdtasia.demo.utils.ApiErrorCode;
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiResponseWrapper {
    ApiErrorCode code() default ApiErrorCode.SUCCESS;
    String value() default "Operation completed successfully";
}
