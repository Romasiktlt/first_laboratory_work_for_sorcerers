package org.parsers;
import java.io.File;

public interface Parser<T> {
    T parse(File file) throws Exception;
    boolean can_parse(File file);
}