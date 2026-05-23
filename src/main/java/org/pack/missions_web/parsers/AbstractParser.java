package org.pack.missions_web.parsers;

import org.pack.missions_web.source.MissionDataSource;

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