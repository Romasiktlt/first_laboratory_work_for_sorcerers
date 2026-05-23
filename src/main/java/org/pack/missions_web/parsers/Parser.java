package org.pack.missions_web.parsers;
import org.pack.missions_web.source.MissionDataSource;

public interface Parser<T> {
    T parse(MissionDataSource source) throws Exception;
    boolean can_parse(MissionDataSource source);
}