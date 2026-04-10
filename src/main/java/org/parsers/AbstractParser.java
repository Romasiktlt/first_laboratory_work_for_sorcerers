package org.parsers;

import org.source.MissionDataSource;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;

public abstract class AbstractParser<T> implements Parser<T> {
    @Override
    public T parse(MissionDataSource source) throws Exception {
        try (InputStream is = source.getInputStream()) {
            return parseFromStream(is);
        }
    }

    protected abstract T parseFromStream(InputStream is) throws Exception;
}