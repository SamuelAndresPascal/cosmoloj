module com.cosmoloj.processor.dao {
    requires java.compiler;
    requires org.slf4j;
    requires com.cosmoloj.util;
    requires com.cosmoloj.processor.common;
    exports com.cosmoloj.processor.dao;
    exports com.cosmoloj.processor.dao.annotation;
}
