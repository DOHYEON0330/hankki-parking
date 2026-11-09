import com.hankki.app.common.model.AdminPageQuery;
import com.hankki.app.post.model.PostDto;
import com.hankki.app.inquiry.model.SuggestionReplyDto;
import com.hankki.app.servicenotice.model.*;
import com.hankki.app.point.model.*;
import com.hankki.app.review.model.ReviewDto;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.lang.reflect.*;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.reflection.ParamNameResolver;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.*;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

/** Oracle SELECT execution and DML parsing only. Never executes INSERT/UPDATE/DELETE/DDL. */
class CheckAdminQueries {
    public static void main(String[] args) throws Exception {
        String url=System.getenv("HANKKI_DB_URL"), user=System.getenv("HANKKI_DB_USERNAME"), password=System.getenv("HANKKI_DB_PASSWORD");
        if(url==null || user==null || password==null) { System.out.println("BLOCKED: HANKKI_DB_* configuration required."); System.exit(2); }
        DriverManager.setLoginTimeout(5);
        SqlSessionFactoryBean builder=new SqlSessionFactoryBean();
        builder.setDataSource(new UnpooledDataSource("oracle.jdbc.OracleDriver",url,user,password));
        builder.setConfigLocation(new ClassPathResource("config/mybatis-config.xml"));
        builder.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mappers/**/*.xml"));
        SqlSessionFactory factory=builder.getObject(); int failures=0;
        try(SqlSession session=factory.openSession()) {
            Connection connection=session.getConnection(); connection.setAutoCommit(false);
            try(Statement command=connection.createStatement()) { command.execute("SET TRANSACTION READ ONLY"); }
            ServiceNoticeQuery noticeQuery=new ServiceNoticeQuery();noticeQuery.setQ("__admin_verification_no_match__");
            AdminPageQuery query=new AdminPageQuery();query.setQ("__admin_verification_no_match__");
            PostDto post=new PostDto();post.setPostId(-1L);post.setCommentId(-1L);post.setHiddenFlag("N");
            ReviewDto review=new ReviewDto();review.setReviewId(-1L);review.setHiddenFlag("N");
            ServiceNoticeDto notice=new ServiceNoticeDto();notice.setNoticeId(-1L);notice.setAdminMemberId(-1L);notice.setCreatedBy(-1L);notice.setTitle("parse only");notice.setContent("parse only");notice.setUsableFlag("N");notice.setUpdatedBy(-1L);
            SuggestionReplyDto reply=new SuggestionReplyDto();reply.setReplyId(-1L);reply.setInquiryId(-1L);reply.setAdminMemberId(-1L);reply.setContent("parse only");
            PointQuery pointQuery=new PointQuery();pointQuery.setQ("__admin_verification_no_match__");pointQuery.normalizePoints();
            PointPolicyForm pointForm=new PointPolicyForm();pointForm.setPointAmount("1");pointForm.setLimitAmount("1");pointForm.setUsableFlag("N");
            PointTransaction pointRow=new PointTransaction();pointRow.setTransactionId(-1L);pointRow.setMemberId(-1L);pointRow.setOriginalTransactionId(-1L);
            pointRow.setTransactionType("__PARSE_ONLY__");pointRow.setPointAmount(BigDecimal.ONE.negate());pointRow.setBalanceAfter(BigDecimal.ZERO);
            pointRow.setSourceType("__PARSE_ONLY__");pointRow.setSourceId(-1L);pointRow.setRequestKey("__PARSE_ONLY__");pointRow.setCancelReason("parse only");pointRow.setCreatedBy(-1L);
            for(String name:new TreeSet<>(factory.getConfiguration().getMappedStatementNames())) {
                if(!name.startsWith("com.hankki.app.")) continue;
                Map<String,Object> params=new HashMap<>();params.put("query",name.contains("ServiceNoticeMapper")?noticeQuery:query);
                if(name.contains("PointMapper")) {params.put("query",pointQuery);params.put("form",pointForm);params.put("amount",BigDecimal.ONE);params.put("expectedBalance",BigDecimal.ONE);}
                params.put("id",-1L);params.put("memberId",-1L);params.put("roleId",-1L);params.put("offset",0L);params.put("end",10L);
                params.put("actor",-1L);params.put("type","__UNMATCHED_TEST_TYPE__");params.put("hidden","Y");params.put("reason","parse only");
                params.put("facilityId",-1L);params.put("status","__PARSE_ONLY__");params.put("note","parse only");
                params.put("suggestionType",null); // Keep the unconfigured dashboard branch as a separate case.
                params.put("asOf",Timestamp.valueOf("2026-11-03 12:00:00"));params.put("start",java.sql.Date.valueOf("2026-06-01"));
                List<Boolean> modes=name.contains("PostMapper")?List.of(false,true):List.of(false);
                for(boolean comments:modes) {
                    params.put("comments",comments); params.put("row",name.contains("InquiryMapper")?reply:post);
                    if(name.contains("PointMapper"))params.put("row",pointRow);
                    if(name.contains("ReviewMapper"))params.put("row",review);
                    Object argument=arguments(factory.getConfiguration(),name,params,notice);
                    org.apache.ibatis.mapping.MappedStatement mapped=factory.getConfiguration().getMappedStatement(name);
                    // NEXTVAL changes a sequence even inside SELECT; inspect its syntax without consuming IDs.
                    boolean select=mapped.getSqlCommandType()==org.apache.ibatis.mapping.SqlCommandType.SELECT && !name.matches(".*\\.lock.*")
                        && !java.util.regex.Pattern.compile("(?i)\\bNEXTVAL\\b").matcher(mapped.getBoundSql(argument).getSql()).find();
                    List<Map<String,Object>> variants=new ArrayList<>(); variants.add(new HashMap<>(params));
                    List<String> statuses=Collections.emptyList();
                    if(name.endsWith(".count") || name.endsWith(".search")) {
                        if(name.contains("ServiceNoticeMapper")) statuses=List.of("Y","N");
                        else if(name.contains("PostMapper") || name.contains("ReviewMapper")) statuses=List.of("VISIBLE","HIDDEN","INACTIVE");
                        else if(name.contains("InquiryMapper")) statuses=List.of("WAITING","ANSWERED");
                    } else if(name.endsWith(".countRequests") || name.endsWith(".searchRequests")) statuses=List.of("PENDING","PROCESSED");
                    for(String status:statuses) {
                        Map<String,Object> variant=new HashMap<>(params);
                        if(name.contains("ServiceNoticeMapper")) {ServiceNoticeQuery q=new ServiceNoticeQuery();q.setQ(noticeQuery.getQ());q.setStatus(status);variant.put("query",q);}
                        else {AdminPageQuery q=new AdminPageQuery();q.setQ(query.getQ());q.setStatus(status);variant.put("query",q);}
                        variants.add(variant);
                    }
                    if(name.contains("InquiryMapper") && (name.endsWith(".count") || name.endsWith(".search"))) {
                        for(String flag:List.of("Y","N")) {Map<String,Object> variant=new HashMap<>(params);AdminPageQuery q=new AdminPageQuery();q.setQ(query.getQ());q.setPublicFlag(flag);variant.put("query",q);variants.add(variant);}
                    }
                    if(name.contains("PostMapper") && name.endsWith(".visibility")) {Map<String,Object> variant=new HashMap<>(params);variant.put("hidden","N");variants.add(variant);}
                    if(name.contains("ReviewMapper") && name.endsWith(".visibility")) {Map<String,Object> variant=new HashMap<>(params);variant.put("hidden","N");variants.add(variant);}
                    if(name.contains("AdminDashboardMapper") && name.endsWith(".summary")) {Map<String,Object> variant=new HashMap<>(params);variant.put("suggestionType","__UNMATCHED_TEST_TYPE__");variants.add(variant);}
                    if(name.contains("PointMapper") && (name.endsWith(".countTransactions") || name.endsWith(".transactions"))) {
                        for(String status:List.of("CREDIT","DEBIT","CANCELLATION")) {
                            Map<String,Object> variant=new HashMap<>(params);PointQuery q=new PointQuery();q.setQ(pointQuery.getQ());q.setStatus(status);
                            q.setSourceType("__NO_MATCH__");q.setFrom("2026-01-01");q.setTo("2026-12-31");q.setMemberId(1L);q.normalizePoints();variant.put("query",q);variants.add(variant);
                        }
                    }
                    if(name.contains("PointMapper") && (name.endsWith(".countMembers") || name.endsWith(".members"))) {
                        for(String balance:List.of("POSITIVE","ZERO","NEGATIVE")) {
                            Map<String,Object> variant=new HashMap<>(params);PointQuery q=new PointQuery();q.setQ(pointQuery.getQ());q.setBalance(balance);q.normalizePoints();variant.put("query",q);variants.add(variant);
                        }
                    }
                    for(int variantIndex=0;variantIndex<variants.size();variantIndex++) {
                    try {
                        Object variantArgument=arguments(factory.getConfiguration(),name,variants.get(variantIndex),notice);
                        if(select) session.selectList(name,variantArgument);
                        else {
                            BoundSql bound=mapped.getBoundSql(variantArgument);String sql=bound.getSql();StringBuilder oracle=new StringBuilder();int bind=0;
                            if(!sql.stripLeading().matches("(?is)^(SELECT|INSERT|UPDATE|DELETE)\\b.*")) throw new IllegalArgumentException("Only SELECT/DML SQL may be parsed; DDL is forbidden");
                            for(char c:sql.toCharArray()) { if(c=='?') oracle.append(":b").append(++bind); else oracle.append(c); }
                            try(CallableStatement parse=connection.prepareCall("DECLARE c INTEGER; BEGIN c := DBMS_SQL.OPEN_CURSOR; BEGIN DBMS_SQL.PARSE(c, ?, DBMS_SQL.NATIVE); EXCEPTION WHEN OTHERS THEN DBMS_SQL.CLOSE_CURSOR(c); RAISE; END; DBMS_SQL.CLOSE_CURSOR(c); END;")) {
                                parse.setString(1,oracle.toString());parse.execute();
                            }
                        }
                        System.out.println("PASS "+(select?"SELECT ":"PARSE_ONLY ")+name+(name.contains("PostMapper")?" comments="+comments:"")+" variant="+variantIndex);
                    } catch(Exception e) {
                        failures++;Throwable cause=e;SQLException sqlFailure=null;
                        for(Throwable item=e;item!=null;item=item.getCause())if(item instanceof SQLException){sqlFailure=(SQLException)item;break;}
                        while(cause.getCause()!=null)cause=cause.getCause();
                        System.out.println("FAIL "+name+" cause="+cause.getClass().getSimpleName()+(sqlFailure==null?"":" code="+sqlFailure.getErrorCode()));
                    }
                    }
                }
            }
            connection.rollback();
        }
        if(failures>0)System.exit(1);
    }

    /** Match the real Mapper method contract: a single scalar must not be sent as a Map.
     * Synthetic IDs/filters match no production row; mutations remain PARSE_ONLY. */
    private static Object arguments(Configuration configuration,String statement,Map<String,Object> supplied,ServiceNoticeDto notice) throws Exception {
        int split=statement.lastIndexOf('.');
        Class<?> mapper=Class.forName(statement.substring(0,split));
        String methodName=statement.substring(split+1);
        String selectKey=org.apache.ibatis.executor.keygen.SelectKeyGenerator.SELECT_KEY_SUFFIX;
        if(methodName.endsWith(selectKey))methodName=methodName.substring(0,methodName.length()-selectKey.length());
        List<Method> methods=new ArrayList<>();
        for(Method method:mapper.getMethods())if(method.getName().equals(methodName))methods.add(method);
        if(methods.size()!=1)throw new IllegalArgumentException("ambiguous Mapper method");
        Method method=methods.get(0);Parameter[] parameters=method.getParameters();Object[] values=new Object[parameters.length];
        for(int i=0;i<parameters.length;i++) {
            Parameter parameter=parameters[i];Param named=parameter.getAnnotation(Param.class);
            String name=named==null?parameter.getName():named.value();Class<?> type=parameter.getType();
            Object existing=supplied.get(name);
            if(existing==null && supplied.containsKey(name) && !type.isPrimitive())values[i]=null;
            else if(existing!=null && boxed(type).isInstance(existing))values[i]=existing;
            else if(type==ServiceNoticeDto.class)values[i]=notice;
            else if(type==RowBounds.class)values[i]=new RowBounds(0,10);
            else if(scalar(type,name)!=null)values[i]=scalar(type,name);
            else if(type==com.hankki.app.facility.model.MapFacilityFilter.class)values[i]=new com.hankki.app.facility.model.MapFacilityFilter(true,true,List.of("단체석"),true,true);	// 기본 생성자가 없어 모든 조건을 켠 값으로 SQL을 확인한다
            else {
                Object bean=type.getDeclaredConstructor().newInstance();
                for(PropertyDescriptor property:Introspector.getBeanInfo(type,Object.class).getPropertyDescriptors()) {
                    Method get=property.getReadMethod(),set=property.getWriteMethod();
                    if(get==null || set==null || get.invoke(bean)!=null)continue;
                    Object value=scalar(property.getPropertyType(),property.getName());
                    if(value!=null)set.invoke(bean,value);
                }
                values[i]=bean;
            }
        }
        return new ParamNameResolver(configuration,method).getNamedParams(values);
    }
    private static Class<?> boxed(Class<?> type) {
        if(type==long.class)return Long.class;if(type==int.class)return Integer.class;
        if(type==boolean.class)return Boolean.class;if(type==double.class)return Double.class;return type;
    }
    private static Object scalar(Class<?> type,String name) {
        type=boxed(type);
        if(type==String.class) {
            if(name.equals("from"))return "2026-01-01";
            if(name.equals("to"))return "2026-12-31";
            return "__admin_verification_no_match__";
        }
        if(type==List.class)return List.of("__admin_verification_no_match__");
        if(type==Long.class)return -1L;
        if(type==Integer.class)return name.toLowerCase(Locale.ROOT).matches(".*(limit|size|end).*")?10:name.equals("offset")?0:-1;
        if(type==Boolean.class)return false;if(type==Double.class)return -1.0;
        if(type==BigDecimal.class)return BigDecimal.ONE;
        if(type==Timestamp.class)return Timestamp.valueOf("2026-11-03 12:00:00");
        if(type==java.sql.Date.class)return java.sql.Date.valueOf("2026-06-01");
        return null;
    }
}
