package com.hankki.app.servicenotice;

import com.hankki.app.servicenotice.model.ServiceNoticeQuery;
import java.io.InputStream;
import java.util.*;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** XML/dynamic SQL checks, not Oracle syntax/execution tests. */
class ServiceNoticeMapperTest {
    @Test void dynamicFiltersAreBoundAndCountMatchesList() throws Exception {
        Configuration config = new Configuration();
        try (InputStream stream = getClass().getResourceAsStream("/mappers/servicenotice/ServiceNoticeMapper.xml")) {
            assertNotNull(stream);
            new XMLMapperBuilder(stream, config, "mappers/servicenotice/ServiceNoticeMapper.xml", config.getSqlFragments()).parse();
        }
        String prefix = "com.hankki.app.servicenotice.mapper.ServiceNoticeMapper.";
        for (String status : List.of("ALL", "Y", "N")) {
            ServiceNoticeQuery query = new ServiceNoticeQuery(); query.setStatus(status); query.setQ("' OR 1=1 --");
            Map<String,Object> args = Map.of("query", query, "offset", 10L, "end", 20L);
            BoundSql count = config.getMappedStatement(prefix + "count").getBoundSql(args);
            BoundSql search = config.getMappedStatement(prefix + "search").getBoundSql(args);
            assertFalse(search.getSql().contains(query.getQ()));
            assertTrue(search.getSql().contains("tblServiceNotice"));
            assertFalse(count.getSql().contains("tblServiceNoticeDto"));
            assertEquals(count.getParameterMappings().size() + 2, search.getParameterMappings().size());
            assertEquals(!"ALL".equals(status), count.getSql().contains("usable_flag ="));
        }
        String auth = config.getMappedStatement(prefix + "countAuthorizedAdmin").getBoundSql(Map.of("memberId", 7L, "roleId", 9001L)).getSql();
        assertTrue(auth.contains("blocked_flag = 'N'")); assertTrue(auth.contains("withdrawn_flag = 'N'"));
        assertTrue(auth.contains("tblAuth"));
        String lock = config.getMappedStatement(prefix + "lock").getBoundSql(Map.of("id", 1L)).getSql();
        assertTrue(lock.contains("FOR UPDATE WAIT 5"));
        assertFalse(config.hasStatement(prefix + "delete"));
    }
}
