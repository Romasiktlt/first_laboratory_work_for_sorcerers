package org.parsers;
import org.source.MissionDataSource;

import java.io.File;

public interface Parser<T> {
    T parse(MissionDataSource source) throws Exception;
    boolean can_parse(MissionDataSource source);
}