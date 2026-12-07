package com.digixmed.pdf.dao;

import cn.hutool.core.util.StrUtil;
import com.digixmed.pdf.pojo.domain.bs.BsPatient;
import com.digixmed.pdf.pojo.domain.bs.ScoreArchive;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 评分表归档查询（customScoreArchive 集合）。
 * <p>
 * 与 score-form 约定：archiveAt 以 UTC 存储、本地时区 +8（tzOffsetHours=8）；
 * 仅调阅 status=active 的归档，cancelled（已取消归档）不参与调阅。
 */
@Repository
public class ScoreArchiveDao extends BaseDao {

    /** 与 score-form config.json tzOffsetHours 一致 */
    private static final ZoneId LOCAL_ZONE = ZoneId.of("UTC+08:00");

    /**
     * 查可调阅归档（active），按 archiveAt 升序（与 GridFS 分支 pdfTime 升序形制一致）。
     *
     * @param mrn          住院号（必填，非空才查）
     * @param formCode     表单 code
     * @param hospitalTime 住院次数（对应调阅参数 inHospitalNum），空则不过滤
     * @param pdfTime      调阅日期（本地日期），空则不过滤
     */
    public List<ScoreArchive> findActive(String mrn, String formCode, String hospitalTime, Date pdfTime) {
        if (StrUtil.isBlank(mrn)) {
            return java.util.Collections.emptyList();
        }
        Criteria cr = Criteria.where("mrn").is(mrn)
                .and("formCode").is(formCode)
                .and("status").is("active");
        if (StrUtil.isNotBlank(hospitalTime)) {
            cr.and("hospitalTime").is(hospitalTime);
        }
        List<ScoreArchive> list = this.mongoTemplate.find(Query.query(cr), ScoreArchive.class);
        if (pdfTime != null) {
            LocalDate day = toLocalDate(pdfTime);
            list = list.stream()
                    .filter(a -> a.getArchiveAt() != null && day.equals(toLocalDate(a.getArchiveAt())))
                    .collect(Collectors.toList());
        }
        list.sort(Comparator.comparing(ScoreArchive::getArchiveAt,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return list;
    }

    /**
     * 已上传归档日期列表（本地日期、降序去重），供前端日期选择。
     */
    public List<Date> findUploadedDates(String mrn, String formCode) {
        if (StrUtil.isBlank(mrn)) {
            return java.util.Collections.emptyList();
        }
        Criteria cr = Criteria.where("mrn").is(mrn)
                .and("formCode").is(formCode)
                .and("status").is("active");
        List<ScoreArchive> list = this.mongoTemplate.find(Query.query(cr), ScoreArchive.class);
        return list.stream()
                .map(ScoreArchive::getArchiveAt)
                .filter(Objects::nonNull)
                .map(this::toLocalDayStart)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
    }

    /** hisPid → mrn（归档集合只存 mrn，调阅可能只传 hisPid） */
    public String mrnOfHisPid(String hisPid) {
        if (StrUtil.isBlank(hisPid)) {
            return "";
        }
        Criteria cr = Criteria.where("hisPid").is(hisPid).and("status").ne("invalid");
        List<BsPatient> list = this.mongoTemplate.find(Query.query(cr), BsPatient.class);
        return list.isEmpty() ? "" : StrUtil.nullToEmpty(list.get(0).getMrn());
    }

    /** UTC 时间 → 本地(+8)日期 */
    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(LOCAL_ZONE).toLocalDate();
    }

    /** UTC 时间 → 本地(+8)当天 00:00（作为日期列表元素） */
    private Date toLocalDayStart(Date utc) {
        LocalDate day = toLocalDate(utc);
        return Date.from(day.atStartOfDay(LOCAL_ZONE).toInstant());
    }
}
