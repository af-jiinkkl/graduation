```mermaid
flowchart TD
    %% 样式定义：加粗字体，深色文字，加深边框
    classDef client fill:#e1f5fe,stroke:#01579b,stroke-width:2px,color:#000,font-weight:bold;
    classDef support fill:#ffe0b2,stroke:#e65100,stroke-width:2px,color:#000,font-weight:bold;
    classDef service fill:#e8f5e9,stroke:#1b5e20,stroke-width:2px,color:#000,font-weight:bold;
    classDef data fill:#f3e5f5,stroke:#4a148c,stroke-width:2px,color:#000,font-weight:bold;
    classDef db fill:#e8eaf6,stroke:#1a237e,stroke-width:2px,color:#000,font-weight:bold;
    classDef env fill:#e3f2fd,stroke:#0d47a1,stroke-width:2px,color:#000,font-weight:bold;
    classDef security fill:#ffebee,stroke:#b71c1c,stroke-width:2px,color:#000,font-weight:bold;

    %% 客户端层
    subgraph ClientLayer [客户端]
        direction LR
        WebClient[Web 浏览器 / Vue3 + Element Plus]:::client
    end

    %% 运行支持层
    subgraph SupportLayer [运行支持层]
        Network[HTTP / HTTPS / RESTful API / DNS]:::support
    end

    %% 服务应用层
    subgraph ServiceLayer [服务应用层]
        direction TB
        %% 第一排服务
        subgraph Row1 [业务模块]
            direction LR
            row1_1[用户管理]:::service
            row1_2[演唱会管理]:::service
            row1_3[场馆管理]:::service
            row1_4[票档管理]:::service
        end
        
        %% 第二排服务
        subgraph Row2 [核心与集成]
            direction LR
            row2_1[订单管理]:::service
            row2_2[支付管理]:::service
            row2_3[第三方服务]:::service
            row2_4[统计分析]:::service
        end
    end

    %% 侧边栏（安全与监控）
    subgraph VerticalLayer [安全与监控]
        direction TB
        Auth[用户鉴权 Sa-Token]:::security
        Log[日志记录 Log4j2]:::security
        GlobalExp[全局异常处理]:::security
    end

    %% 数据层
    subgraph DataProcessLayer [数据层]
        direction LR
        MyBatis[MyBatis-Plus持久化]:::data
        Trans[Spring 事务控制]:::data
        CacheCtrl[Redis 缓存控制]:::data
    end

    %% 数据库层
    subgraph DBLayer [数据库]
        direction LR
        MySQL[(MySQL 8.0)]:::db
        Redis[(Redis 缓存)]:::db
    end

    %% 运行环境
    subgraph EnvLayer [运行环境]
        direction LR
        JDK[JDK 1.8]:::env
        SB[Spring Boot 2.7]:::env
        VUE[Vue 3]:::env
        Node[Node.js]:::env
    end

    %% 连接关系
    ClientLayer --> SupportLayer
    SupportLayer --> ServiceLayer
    
    %% 强制 ServiceLayer 内部布局
    Row1 ~~~ Row2

    %% 跨层连接
    ServiceLayer <--> DataProcessLayer
    DataProcessLayer <--> DBLayer
    DBLayer -.-> EnvLayer

    %% 侧边栏连接
    VerticalLayer -.-> ServiceLayer
```