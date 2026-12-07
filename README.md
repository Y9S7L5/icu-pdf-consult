# icu-pdf-consult — PDF 调阅服务（BS 重症系统版）

> 依据 `E:\深医\工具及资料\通用版PDF调阅\pdf-consult.jar` 的逻辑完整重建的源码工程（反编译源码 `pdf-consult.jar.src.zip` 对照还原）。
> 当前仅实现 **BS（bs-baseline / SmartCare）重症系统**的调阅功能，CS 老版/基线版已略去；
> 保留 systemType 配置与分层结构，后续接入其他系统时在 DAO/Service 的分支点扩展即可。

---

## 功能

为重症系统提供**已归档表单 PDF 的 URL 调阅服务**：

- `GET /pdf/doConsult` —— 调阅 PDF（`uploadPDFRecord` 查归档记录 → GridFS 取 PDF → 多份按 pdfTime 排序 PDFBox 合并 → 流式输出，响应头 `totalPage`）；归档表无记录时兜底请求 SmartCare（`/customNurseForm/findPdf`）
- `POST /pdf/icuTime` —— 患者 ICU 入/出时间（前端日期范围选择用，入科时间按班次起点修正）
- `GET /otherInfo/getAllDept` —— 科室列表（当前患者科室排首位，末尾附「全部」）
- `GET /otherInfo/getFormConfig` —— 表单清单（`config/ConfigFormMap.properties` 优先，空则查 `configFormPrint` 集合）
- `GET /otherInfo/getUploadedDates` —— 已上传归档日期（降序去重）
- `GET /otherInfo/v` —— 系统版本
- 前端页面 `icupdf.html`（原 jar 同款静态资源）：
  `http://ip:port/icupdf.html#/index?mrn=xxx&inHospitalNum=xxx&formCode=xxx&pdfTime=2026-12-01 00:00&deptCode=xxx`
  参数带 `*` 的为必填：`*mrn`（或改用 `hisPid`）；`inHospitalNum` 住院次数、`formCode` 归档表单 code、`pdfTime` 归档日期、`deptCode` 科室编码为选填。

## 与原 jar 的差异

| 项 | 说明 |
|---|---|
| CS 系统 | `cs-old` / `cs-baseline` 分支未实现（按要求仅做 BS），DAO 中保留扩展注释 |
| `@Value("{version}")` | 原 jar 此处为笔误（字面量 `{version}`，`/otherInfo/v` 会原样返回该串），已修正为 `${version}` |
| DateConstant | 仅保留调阅链路用到的 3 个方法（原 849 行含大量未用年龄计算等，需要时可从 `pdf-consult.jar.src.zip` 回补） |
| 其余逻辑 | 查询条件、集合名、合并顺序、响应头、兜底 Feign 调用等均与原 jar 一致 |

## 数据结构（SmartCare / Mongo）

| 集合 | 用途 |
|---|---|
| `uploadPDFRecord` | 归档 PDF 上传记录（`pdfGridId` 指向 GridFS 文件；`hospitalTime` = 住院次数） |
| `patient` | 患者（`status` != invalid；`icuAdmissionTime`/`icuDischargeTime`；`hospitalTime` = 住院次数） |
| `department` | 科室（code/name） |
| `configFormPrint` | 归档表单配置（`formPigeonhole[]`，仅 selected 且 valid 项生效） |
| `initSystemConfig` | 班次配置（`banCiInfoList[0].banCiStartHour` 修正入科日期） |
| GridFS 桶 `pdf` | 归档 PDF 文件本体（桶名由 `gridFsBucket` 配置） |

## 构建与部署

```bash
# 构建（Java 8+ / Maven），产物在 deploy/：pdf-consult.jar + lib/ + config/
mvn clean package

# 修改 deploy/config/ 下配置后启动（工作目录须能看到 config/）
cd deploy
nohup java -jar pdf-consult.jar >/dev/null 2>&1 &
```

## 配置（deploy/config/，启动前修改）

### application.yml

```yaml
systemType: 'bs-baseline'   # 系统类型（当前仅实现 BS）
gridFsBucket: 'pdf'         # 归档 PDF 的 GridFS 桶名（BS 默认 pdf）
```

### application-dev.yml / application-prod.yml

```yaml
server:
  port: 8081
spring:
  data:
    mongodb:
      host: xxx            # 重症数据库连接信息（BS 为 SmartCare 库）
      port: 27017
      database: SmartCare
      username: xxx
      password: xxx
version: '2026-12-04'       # /otherInfo/v 返回的版本
```

### ConfigFormMap.properties

需要调阅的表单清单（`表单name=表单code`，顺序即页面展示顺序）。
**未配置或为空时**，回落到 SmartCare `configFormPrint` 集合按科室取归档表单。

### ConfigDeptMap.properties

`科室名称=科室编码`。仅 cs-old 使用；BS 从 `department` 集合读取，保留文件仅为部署结构一致。

## 目录结构

```
icu-pdf-consult/
├── pom.xml                       # 薄包构建：pdf-consult.jar + lib/ + config/ 输出到 deploy/
├── config/                       # 外置配置模板（打包时复制进 deploy/config/）
└── src/main/
    ├── java/com/digixmed/pdf/
    │   ├── PdfConsultApplication.java        # 启动类（@EnableFeignClients）
    │   ├── config/                           # AppConfig / GridFsConfig / InitSystemConfig / BanCiInfoConfig
    │   ├── dao/                              # UploadRecordDao / PatientDao / GridFsDao / ConfigFormDao / DepartmentDao / InitSystemConfigDao
    │   ├── pojo/domain/bs/                   # BsUploadRecord / BsPatient / BsDepartment / BsFormConfig / FormPigeonhole
    │   ├── pojo/dto/                         # UploadRecordDTO / PatientDTO / CodeToNameDTO
    │   ├── services/                         # PdfConsultService / OtherInfoService / feign/SmartCareFeign
    │   ├── utils/                            # DateConstant / EntityConvertUtils / MyCollectionUtil / OrderedProperties
    │   └── web/                              # controller / dto(R、RequestParamDTO)
    └── resources/
        ├── logback.xml
        └── static/                           # icupdf.html 及前端资源（原 jar 同款）
```

## 后续扩展其他系统

1. `pojo/domain/` 下新增目标系统的实体（对应其 MongoDB 集合）
2. `UploadRecordDao` / `PatientDao` / `ConfigFormDao` / `DepartmentDao` 中按 `systemType` 加分支（已留注释）
3. `application.yml` 的 `systemType` 选中对应类型
