package com.digixmed.pdf.dao;

import com.mongodb.client.gridfs.GridFSFindIterable;
import com.mongodb.client.gridfs.model.GridFSFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GridFS 文件读取（归档 PDF 桶）。
 */
@Repository
public class GridFsDao extends BaseDao {

    private static final Logger log = LoggerFactory.getLogger(GridFsDao.class);

    @Resource(name = "gridFsPdfTemplate")
    private GridFsTemplate gridFsPdfTemplate;

    public InputStream getFileInputStreamById(String id) {
        try {
            GridFSFile gridFSFile = this.gridFsPdfTemplate.findOne(Query.query(Criteria.where("_id").is(id)));
            if (null == gridFSFile) return null;
            return this.gridFsPdfTemplate.getResource(gridFSFile).getInputStream();
        } catch (Exception e) {
            log.error("查询失败，原因为：", e);
            return null;
        }
    }

    public Map<String, InputStream> getFileByIdIn(List<String> idList) {
        try {
            Map<String, InputStream> gridFSFileMap = new HashMap<>();
            GridFSFindIterable gridFSFiles = this.gridFsPdfTemplate.find(Query.query(Criteria.where("_id").in(idList)));
            gridFSFiles.forEach(gridFSFile -> {
                try {
                    InputStream inputStream = this.gridFsPdfTemplate.getResource(gridFSFile).getInputStream();
                    gridFSFileMap.put(gridFSFile.getObjectId().toString(), inputStream);
                } catch (IOException ignored) {
                    gridFSFileMap.put(gridFSFile.getObjectId().toString(), null);
                }
            });
            return gridFSFileMap;
        } catch (Exception e) {
            log.error("查询文件流出现错误:", e);
            return null;
        }
    }
}
