package org.parsers;

import java.io.File;
import java.io.FileNotFoundException;

public abstract class AbstractParser<T> implements Parser<T> {
    @Override
    public T parse(File file) throws Exception {
        if (file == null || !file.exists()) {
            throw new FileNotFoundException();
        }
        return parseFile(file);
    }

    protected abstract T parseFile(File file) throws Exception;
}