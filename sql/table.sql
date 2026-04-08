-- ----------------------------
-- 1、部门表
-- ----------------------------
drop table if exists sys_dept;
create table sys_dept (
  dept_id           bigint(20)      not null auto_increment    comment '部门id',
  parent_id         bigint(20)      default 0                  comment '父部门id',
  ancestors         varchar(50)     default ''                 comment '祖级列表',
  dept_name         varchar(30)     default ''                 comment '部门名称',
  order_num         int(4)          default 0                  comment '显示顺序',
  leader            varchar(20)     default null               comment '负责人',
  phone             varchar(11)     default null               comment '联系电话',
  email             varchar(50)     default null               comment '邮箱',
  status            char(1)         default '0'                comment '部门状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (dept_id)
) engine=innodb auto_increment=200 comment = '部门表';

-- ----------------------------
-- 初始化-部门表数据
-- ----------------------------
insert into sys_dept values(100,  0,   '0',          '科技',   0, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(101,  100, '0,100',      '深圳总公司', 1, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(102,  100, '0,100',      '长沙分公司', 2, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(103,  101, '0,100,101',  '研发部门',   1, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(104,  101, '0,100,101',  '市场部门',   2, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(105,  101, '0,100,101',  '测试部门',   3, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(106,  101, '0,100,101',  '财务部门',   4, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(107,  101, '0,100,101',  '运维部门',   5, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(108,  102, '0,100,102',  '市场部门',   1, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);
insert into sys_dept values(109,  102, '0,100,102',  '财务部门',   2, 'admin', '15888888888', 'ry@qq.com', '0', '0', 'admin', sysdate(), '', null);


-- ----------------------------
-- 2、用户信息表
-- ----------------------------
drop table if exists sys_user;
create table sys_user (
  user_id           bigint(20)      not null auto_increment    comment '用户ID',
  dept_id           bigint(20)      default null               comment '部门ID',
  user_name         varchar(30)     not null                   comment '用户账号',
  nick_name         varchar(30)     not null                   comment '用户昵称',
  user_type         varchar(2)      default '00'               comment '用户类型（00系统用户）',
  email             varchar(50)     default ''                 comment '用户邮箱',
  phonenumber       varchar(11)     default ''                 comment '手机号码',
  sex               char(1)         default '0'                comment '用户性别（0男 1女 2未知）',
  avatar            varchar(100)    default ''                 comment '头像地址',
  password          varchar(100)    default ''                 comment '密码',
  status            char(1)         default '0'                comment '账号状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  login_ip          varchar(128)    default ''                 comment '最后登录IP',
  login_date        datetime                                   comment '最后登录时间',
  pwd_update_date   datetime                                   comment '密码最后更新时间',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (user_id)
) engine=innodb auto_increment=100 comment = '用户信息表';

-- ----------------------------
-- 初始化-用户信息表数据
-- ----------------------------
insert into sys_user values(1,  103, 'admin', 'admin', '00', 'admin@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '管理员');
insert into sys_user values(2,  105, 'ry',    'ry', '00', 'ry@qq.com',  '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '测试员');


-- ----------------------------
-- 3、岗位信息表
-- ----------------------------
drop table if exists sys_post;
create table sys_post
(
  post_id       bigint(20)      not null auto_increment    comment '岗位ID',
  post_code     varchar(64)     not null                   comment '岗位编码',
  post_name     varchar(50)     not null                   comment '岗位名称',
  post_sort     int(4)          not null                   comment '显示顺序',
  status        char(1)         not null                   comment '状态（0正常 1停用）',
  create_by     varchar(64)     default ''                 comment '创建者',
  create_time   datetime                                   comment '创建时间',
  update_by     varchar(64)     default ''			       comment '更新者',
  update_time   datetime                                   comment '更新时间',
  remark        varchar(500)    default null               comment '备注',
  primary key (post_id)
) engine=innodb comment = '岗位信息表';

-- ----------------------------
-- 初始化-岗位信息表数据
-- ----------------------------
insert into sys_post values(1, 'ceo',  '董事长',    1, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(2, 'se',   '项目经理',  2, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(3, 'hr',   '人力资源',  3, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(4, 'user', '普通员工',  4, '0', 'admin', sysdate(), '', null, '');


-- ----------------------------
-- 4、角色信息表
-- ----------------------------
drop table if exists sys_role;
create table sys_role (
  role_id              bigint(20)      not null auto_increment    comment '角色ID',
  role_name            varchar(30)     not null                   comment '角色名称',
  role_key             varchar(100)    not null                   comment '角色权限字符串',
  role_sort            int(4)          not null                   comment '显示顺序',
  data_scope           char(1)         default '1'                comment '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  menu_check_strictly  tinyint(1)      default 1                  comment '菜单树选择项是否关联显示',
  dept_check_strictly  tinyint(1)      default 1                  comment '部门树选择项是否关联显示',
  status               char(1)         not null                   comment '角色状态（0正常 1停用）',
  del_flag             char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by            varchar(64)     default ''                 comment '创建者',
  create_time          datetime                                   comment '创建时间',
  update_by            varchar(64)     default ''                 comment '更新者',
  update_time          datetime                                   comment '更新时间',
  remark               varchar(500)    default null               comment '备注',
  primary key (role_id)
) engine=innodb auto_increment=100 comment = '角色信息表';

-- ----------------------------
-- 初始化-角色信息表数据
-- ----------------------------
insert into sys_role values('1', '超级管理员',  'admin',  1, 1, 1, 1, '0', '0', 'admin', sysdate(), '', null, '超级管理员');
insert into sys_role values('2', '普通角色',    'common', 2, 2, 1, 1, '0', '0', 'admin', sysdate(), '', null, '普通角色');


-- ----------------------------
-- 5、菜单权限表
-- ----------------------------
drop table if exists sys_menu;
create table sys_menu (
  menu_id           bigint(20)      not null auto_increment    comment '菜单ID',
  menu_name         varchar(50)     not null                   comment '菜单名称',
  parent_id         bigint(20)      default 0                  comment '父菜单ID',
  order_num         int(4)          default 0                  comment '显示顺序',
  path              varchar(200)    default ''                 comment '路由地址',
  component         varchar(255)    default null               comment '组件路径',
  query             varchar(255)    default null               comment '路由参数',
  route_name        varchar(50)     default ''                 comment '路由名称',
  is_frame          int(1)          default 1                  comment '是否为外链（0是 1否）',
  is_cache          int(1)          default 0                  comment '是否缓存（0缓存 1不缓存）',
  menu_type         char(1)         default ''                 comment '菜单类型（M目录 C菜单 F按钮）',
  visible           char(1)         default 0                  comment '菜单状态（0显示 1隐藏）',
  status            char(1)         default 0                  comment '菜单状态（0正常 1停用）',
  perms             varchar(100)    default null               comment '权限标识',
  icon              varchar(100)    default '#'                comment '菜单图标',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
  primary key (menu_id)
) engine=innodb auto_increment=2000 comment = '菜单权限表';

-- ----------------------------
-- 初始化-菜单信息表数据
-- ----------------------------
-- 一级菜单
insert into sys_menu values('1', '系统管理', '0', '1', 'system',           null, '', '', 1, 0, 'M', '0', '0', '', 'system',   'admin', sysdate(), '', null, '系统管理目录');
insert into sys_menu values('2', '系统监控', '0', '2', 'monitor',          null, '', '', 1, 0, 'M', '0', '0', '', 'monitor',  'admin', sysdate(), '', null, '系统监控目录');
# insert into sys_menu values('3', '系统工具', '0', '3', 'tool',             null, '', '', 1, 0, 'M', '0', '0', '', 'tool',     'admin', sysdate(), '', null, '系统工具目录');
-- 二级菜单
insert into sys_menu values('100',  '用户管理', '1',   '1', 'user',       'system/user/index',        '', '', 1, 0, 'C', '0', '0', 'system:user:list',        'user',          'admin', sysdate(), '', null, '用户管理菜单');
insert into sys_menu values('101',  '角色管理', '1',   '2', 'role',       'system/role/index',        '', '', 1, 0, 'C', '0', '0', 'system:role:list',        'peoples',       'admin', sysdate(), '', null, '角色管理菜单');
insert into sys_menu values('102',  '菜单管理', '1',   '3', 'menu',       'system/menu/index',        '', '', 1, 0, 'C', '0', '0', 'system:menu:list',        'tree-table',    'admin', sysdate(), '', null, '菜单管理菜单');
insert into sys_menu values('103',  '部门管理', '1',   '4', 'dept',       'system/dept/index',        '', '', 1, 0, 'C', '0', '0', 'system:dept:list',        'tree',          'admin', sysdate(), '', null, '部门管理菜单');
insert into sys_menu values('104',  '岗位管理', '1',   '5', 'post',       'system/post/index',        '', '', 1, 0, 'C', '0', '0', 'system:post:list',        'post',          'admin', sysdate(), '', null, '岗位管理菜单');
insert into sys_menu values('105',  '字典管理', '1',   '6', 'dict',       'system/dict/index',        '', '', 1, 0, 'C', '0', '0', 'system:dict:list',        'dict',          'admin', sysdate(), '', null, '字典管理菜单');
insert into sys_menu values('106',  '参数设置', '1',   '7', 'config',     'system/config/index',      '', '', 1, 0, 'C', '0', '0', 'system:config:list',      'edit',          'admin', sysdate(), '', null, '参数设置菜单');
# insert into sys_menu values('107',  '通知公告', '1',   '8', 'notice',     'system/notice/index',      '', '', 1, 0, 'C', '0', '0', 'system:notice:list',      'message',       'admin', sysdate(), '', null, '通知公告菜单');
insert into sys_menu values('108',  '日志管理', '1',   '9', 'log',        '',                         '', '', 1, 0, 'M', '0', '0', '',                        'log',           'admin', sysdate(), '', null, '日志管理菜单');
insert into sys_menu values('109',  '在线用户', '2',   '1', 'online',     'monitor/online/index',     '', '', 1, 0, 'C', '0', '0', 'monitor:online:list',     'online',        'admin', sysdate(), '', null, '在线用户菜单');
insert into sys_menu values('110',  '定时任务', '2',   '2', 'job',        'monitor/job/index',        '', '', 1, 0, 'C', '0', '0', 'monitor:job:list',        'job',           'admin', sysdate(), '', null, '定时任务菜单');
insert into sys_menu values('111',  '数据监控', '2',   '3', 'druid',      'monitor/druid/index',      '', '', 1, 0, 'C', '0', '0', 'monitor:druid:list',      'druid',         'admin', sysdate(), '', null, '数据监控菜单');
insert into sys_menu values('112',  '服务监控', '2',   '4', 'server',     'monitor/server/index',     '', '', 1, 0, 'C', '0', '0', 'monitor:server:list',     'server',        'admin', sysdate(), '', null, '服务监控菜单');
insert into sys_menu values('113',  '缓存监控', '2',   '5', 'cache',      'monitor/cache/index',      '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis',         'admin', sysdate(), '', null, '缓存监控菜单');
insert into sys_menu values('114',  '缓存列表', '2',   '6', 'cacheList',  'monitor/cache/list',       '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list',      'redis-list',    'admin', sysdate(), '', null, '缓存列表菜单');
insert into sys_menu values('115',  '表单构建', '3',   '1', 'build',      'tool/build/index',         '', '', 1, 0, 'C', '0', '0', 'tool:build:list',         'build',         'admin', sysdate(), '', null, '表单构建菜单');
insert into sys_menu values('116',  '代码生成', '3',   '2', 'gen',        'tool/gen/index',           '', '', 1, 0, 'C', '0', '0', 'tool:gen:list',           'code',          'admin', sysdate(), '', null, '代码生成菜单');
insert into sys_menu values('117',  '系统接口', '3',   '3', 'swagger',    'tool/swagger/index',       '', '', 1, 0, 'C', '0', '0', 'tool:swagger:list',       'swagger',       'admin', sysdate(), '', null, '系统接口菜单');
-- 三级菜单
insert into sys_menu values('500',  '操作日志', '108', '1', 'operlog',    'monitor/operlog/index',    '', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list',    'form',          'admin', sysdate(), '', null, '操作日志菜单');
insert into sys_menu values('501',  '登录日志', '108', '2', 'logininfor', 'monitor/logininfor/index', '', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor',    'admin', sysdate(), '', null, '登录日志菜单');
-- 用户管理按钮
insert into sys_menu values('1000', '用户查询', '100', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1001', '用户新增', '100', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1002', '用户修改', '100', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1003', '用户删除', '100', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1004', '用户导出', '100', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:export',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1005', '用户导入', '100', '6',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:import',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1006', '重置密码', '100', '7',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd',       '#', 'admin', sysdate(), '', null, '');
-- 角色管理按钮
insert into sys_menu values('1007', '角色查询', '101', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1008', '角色新增', '101', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1009', '角色修改', '101', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1010', '角色删除', '101', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1011', '角色导出', '101', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:export',         '#', 'admin', sysdate(), '', null, '');
-- 菜单管理按钮
insert into sys_menu values('1012', '菜单查询', '102', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1013', '菜单新增', '102', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1014', '菜单修改', '102', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1015', '菜单删除', '102', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove',         '#', 'admin', sysdate(), '', null, '');
-- 部门管理按钮
# insert into sys_menu values('1016', '部门查询', '103', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query',          '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1017', '部门新增', '103', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add',            '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1018', '部门修改', '103', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit',           '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1019', '部门删除', '103', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove',         '#', 'admin', sysdate(), '', null, '');
# -- 岗位管理按钮
# insert into sys_menu values('1020', '岗位查询', '104', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:query',          '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1021', '岗位新增', '104', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:add',            '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1022', '岗位修改', '104', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit',           '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1023', '岗位删除', '104', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove',         '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1024', '岗位导出', '104', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:export',         '#', 'admin', sysdate(), '', null, '');
-- 字典管理按钮
insert into sys_menu values('1025', '字典查询', '105', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1026', '字典新增', '105', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1027', '字典修改', '105', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1028', '字典删除', '105', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1029', '字典导出', '105', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:export',         '#', 'admin', sysdate(), '', null, '');
-- 参数设置按钮
insert into sys_menu values('1030', '参数查询', '106', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:query',        '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1031', '参数新增', '106', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:add',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1032', '参数修改', '106', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:edit',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1033', '参数删除', '106', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:remove',       '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1034', '参数导出', '106', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:export',       '#', 'admin', sysdate(), '', null, '');
-- 通知公告按钮
insert into sys_menu values('1035', '公告查询', '107', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:query',        '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1036', '公告新增', '107', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:add',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1037', '公告修改', '107', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1038', '公告删除', '107', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove',       '#', 'admin', sysdate(), '', null, '');
-- 操作日志按钮
insert into sys_menu values('1039', '操作查询', '500', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query',      '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1040', '操作删除', '500', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove',     '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1041', '日志导出', '500', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export',     '#', 'admin', sysdate(), '', null, '');
-- 登录日志按钮
insert into sys_menu values('1042', '登录查询', '501', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1043', '登录删除', '501', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1044', '日志导出', '501', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1045', '账户解锁', '501', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock',  '#', 'admin', sysdate(), '', null, '');
-- 在线用户按钮
insert into sys_menu values('1046', '在线查询', '109', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query',       '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1047', '批量强退', '109', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1048', '单条强退', '109', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', sysdate(), '', null, '');
-- 定时任务按钮
insert into sys_menu values('1049', '任务查询', '110', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query',          '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1050', '任务新增', '110', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add',            '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1051', '任务修改', '110', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit',           '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1052', '任务删除', '110', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove',         '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1053', '状态修改', '110', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('1054', '任务导出', '110', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export',         '#', 'admin', sysdate(), '', null, '');
-- 代码生成按钮
# insert into sys_menu values('1055', '生成查询', '116', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query',             '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1056', '生成修改', '116', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit',              '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1057', '生成删除', '116', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove',            '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1058', '导入代码', '116', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import',            '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1059', '预览代码', '116', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview',           '#', 'admin', sysdate(), '', null, '');
# insert into sys_menu values('1060', '生成代码', '116', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code',              '#', 'admin', sysdate(), '', null, '');


-- ----------------------------
-- 6、用户和角色关联表  用户N-1角色
-- ----------------------------
drop table if exists sys_user_role;
create table sys_user_role (
  user_id   bigint(20) not null comment '用户ID',
  role_id   bigint(20) not null comment '角色ID',
  primary key(user_id, role_id)
) engine=innodb comment = '用户和角色关联表';

-- ----------------------------
-- 初始化-用户和角色关联表数据
-- ----------------------------
insert into sys_user_role values ('1', '1');
insert into sys_user_role values ('2', '2');


-- ----------------------------
-- 7、角色和菜单关联表  角色1-N菜单
-- ----------------------------
drop table if exists sys_role_menu;
create table sys_role_menu (
  role_id   bigint(20) not null comment '角色ID',
  menu_id   bigint(20) not null comment '菜单ID',
  primary key(role_id, menu_id)
) engine=innodb comment = '角色和菜单关联表';

-- ----------------------------
-- 初始化-角色和菜单关联表数据
-- ----------------------------
insert into sys_role_menu values ('2', '1');
insert into sys_role_menu values ('2', '2');
insert into sys_role_menu values ('2', '3');
insert into sys_role_menu values ('2', '4');
insert into sys_role_menu values ('2', '100');
insert into sys_role_menu values ('2', '101');
insert into sys_role_menu values ('2', '102');
insert into sys_role_menu values ('2', '103');
insert into sys_role_menu values ('2', '104');
insert into sys_role_menu values ('2', '105');
insert into sys_role_menu values ('2', '106');
insert into sys_role_menu values ('2', '107');
insert into sys_role_menu values ('2', '108');
insert into sys_role_menu values ('2', '109');
insert into sys_role_menu values ('2', '110');
insert into sys_role_menu values ('2', '111');
insert into sys_role_menu values ('2', '112');
insert into sys_role_menu values ('2', '113');
insert into sys_role_menu values ('2', '114');
insert into sys_role_menu values ('2', '115');
insert into sys_role_menu values ('2', '116');
insert into sys_role_menu values ('2', '117');
insert into sys_role_menu values ('2', '500');
insert into sys_role_menu values ('2', '501');
insert into sys_role_menu values ('2', '1000');
insert into sys_role_menu values ('2', '1001');
insert into sys_role_menu values ('2', '1002');
insert into sys_role_menu values ('2', '1003');
insert into sys_role_menu values ('2', '1004');
insert into sys_role_menu values ('2', '1005');
insert into sys_role_menu values ('2', '1006');
insert into sys_role_menu values ('2', '1007');
insert into sys_role_menu values ('2', '1008');
insert into sys_role_menu values ('2', '1009');
insert into sys_role_menu values ('2', '1010');
insert into sys_role_menu values ('2', '1011');
insert into sys_role_menu values ('2', '1012');
insert into sys_role_menu values ('2', '1013');
insert into sys_role_menu values ('2', '1014');
insert into sys_role_menu values ('2', '1015');
insert into sys_role_menu values ('2', '1016');
insert into sys_role_menu values ('2', '1017');
insert into sys_role_menu values ('2', '1018');
insert into sys_role_menu values ('2', '1019');
insert into sys_role_menu values ('2', '1020');
insert into sys_role_menu values ('2', '1021');
insert into sys_role_menu values ('2', '1022');
insert into sys_role_menu values ('2', '1023');
insert into sys_role_menu values ('2', '1024');
insert into sys_role_menu values ('2', '1025');
insert into sys_role_menu values ('2', '1026');
insert into sys_role_menu values ('2', '1027');
insert into sys_role_menu values ('2', '1028');
insert into sys_role_menu values ('2', '1029');
insert into sys_role_menu values ('2', '1030');
insert into sys_role_menu values ('2', '1031');
insert into sys_role_menu values ('2', '1032');
insert into sys_role_menu values ('2', '1033');
insert into sys_role_menu values ('2', '1034');
insert into sys_role_menu values ('2', '1035');
insert into sys_role_menu values ('2', '1036');
insert into sys_role_menu values ('2', '1037');
insert into sys_role_menu values ('2', '1038');
insert into sys_role_menu values ('2', '1039');
insert into sys_role_menu values ('2', '1040');
insert into sys_role_menu values ('2', '1041');
insert into sys_role_menu values ('2', '1042');
insert into sys_role_menu values ('2', '1043');
insert into sys_role_menu values ('2', '1044');
insert into sys_role_menu values ('2', '1045');
insert into sys_role_menu values ('2', '1046');
insert into sys_role_menu values ('2', '1047');
insert into sys_role_menu values ('2', '1048');
insert into sys_role_menu values ('2', '1049');
insert into sys_role_menu values ('2', '1050');
insert into sys_role_menu values ('2', '1051');
insert into sys_role_menu values ('2', '1052');
insert into sys_role_menu values ('2', '1053');
insert into sys_role_menu values ('2', '1054');
insert into sys_role_menu values ('2', '1055');
insert into sys_role_menu values ('2', '1056');
insert into sys_role_menu values ('2', '1057');
insert into sys_role_menu values ('2', '1058');
insert into sys_role_menu values ('2', '1059');
insert into sys_role_menu values ('2', '1060');

-- ----------------------------
-- 8、角色和部门关联表  角色1-N部门
-- ----------------------------
drop table if exists sys_role_dept;
create table sys_role_dept (
  role_id   bigint(20) not null comment '角色ID',
  dept_id   bigint(20) not null comment '部门ID',
  primary key(role_id, dept_id)
) engine=innodb comment = '角色和部门关联表';

-- ----------------------------
-- 初始化-角色和部门关联表数据
-- ----------------------------
insert into sys_role_dept values ('2', '100');
insert into sys_role_dept values ('2', '101');
insert into sys_role_dept values ('2', '105');


-- ----------------------------
-- 9、用户与岗位关联表  用户1-N岗位
-- ----------------------------
drop table if exists sys_user_post;
create table sys_user_post
(
  user_id   bigint(20) not null comment '用户ID',
  post_id   bigint(20) not null comment '岗位ID',
  primary key (user_id, post_id)
) engine=innodb comment = '用户与岗位关联表';

-- ----------------------------
-- 初始化-用户与岗位关联表数据
-- ----------------------------
insert into sys_user_post values ('1', '1');
insert into sys_user_post values ('2', '2');


-- ----------------------------
-- 10、操作日志记录
-- ----------------------------
drop table if exists sys_oper_log;
create table sys_oper_log (
  oper_id           bigint(20)      not null auto_increment    comment '日志主键',
  title             varchar(50)     default ''                 comment '模块标题',
  business_type     int(2)          default 0                  comment '业务类型（0其它 1新增 2修改 3删除）',
  method            varchar(200)    default ''                 comment '方法名称',
  request_method    varchar(10)     default ''                 comment '请求方式',
  operator_type     int(1)          default 0                  comment '操作类别（0其它 1后台用户 2手机端用户）',
  oper_name         varchar(50)     default ''                 comment '操作人员',
  dept_name         varchar(50)     default ''                 comment '部门名称',
  oper_url          varchar(255)    default ''                 comment '请求URL',
  oper_ip           varchar(128)    default ''                 comment '主机地址',
  oper_location     varchar(255)    default ''                 comment '操作地点',
  oper_param        varchar(2000)   default ''                 comment '请求参数',
  json_result       varchar(2000)   default ''                 comment '返回参数',
  status            int(1)          default 0                  comment '操作状态（0正常 1异常）',
  error_msg         varchar(2000)   default ''                 comment '错误消息',
  oper_time         datetime                                   comment '操作时间',
  cost_time         bigint(20)      default 0                  comment '消耗时间',
  primary key (oper_id),
  key idx_sys_oper_log_bt (business_type),
  key idx_sys_oper_log_s  (status),
  key idx_sys_oper_log_ot (oper_time)
) engine=innodb auto_increment=100 comment = '操作日志记录';


-- ----------------------------
-- 11、字典类型表
-- ----------------------------
drop table if exists sys_dict_type;
create table sys_dict_type
(
  dict_id          bigint(20)      not null auto_increment    comment '字典主键',
  dict_name        varchar(100)    default ''                 comment '字典名称',
  dict_type        varchar(100)    default ''                 comment '字典类型',
  status           char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  remark           varchar(500)    default null               comment '备注',
  primary key (dict_id),
  unique (dict_type)
) engine=innodb auto_increment=100 comment = '字典类型表';

insert into sys_dict_type values(1,  '用户性别', 'sys_user_sex',        '0', 'admin', sysdate(), '', null, '用户性别列表');
insert into sys_dict_type values(2,  '菜单状态', 'sys_show_hide',       '0', 'admin', sysdate(), '', null, '菜单状态列表');
insert into sys_dict_type values(3,  '系统开关', 'sys_normal_disable',  '0', 'admin', sysdate(), '', null, '系统开关列表');
insert into sys_dict_type values(4,  '任务状态', 'sys_job_status',      '0', 'admin', sysdate(), '', null, '任务状态列表');
insert into sys_dict_type values(5,  '任务分组', 'sys_job_group',       '0', 'admin', sysdate(), '', null, '任务分组列表');
insert into sys_dict_type values(6,  '系统是否', 'sys_yes_no',          '0', 'admin', sysdate(), '', null, '系统是否列表');
insert into sys_dict_type values(7,  '通知类型', 'sys_notice_type',     '0', 'admin', sysdate(), '', null, '通知类型列表');
insert into sys_dict_type values(8,  '通知状态', 'sys_notice_status',   '0', 'admin', sysdate(), '', null, '通知状态列表');
insert into sys_dict_type values(9,  '操作类型', 'sys_oper_type',       '0', 'admin', sysdate(), '', null, '操作类型列表');
insert into sys_dict_type values(10, '系统状态', 'sys_common_status',   '0', 'admin', sysdate(), '', null, '登录状态列表');


-- ----------------------------
-- 12、字典数据表
-- ----------------------------
drop table if exists sys_dict_data;
create table sys_dict_data
(
  dict_code        bigint(20)      not null auto_increment    comment '字典编码',
  dict_sort        int(4)          default 0                  comment '字典排序',
  dict_label       varchar(100)    default ''                 comment '字典标签',
  dict_value       varchar(100)    default ''                 comment '字典键值',
  dict_type        varchar(100)    default ''                 comment '字典类型',
  css_class        varchar(100)    default null               comment '样式属性（其他样式扩展）',
  list_class       varchar(100)    default null               comment '表格回显样式',
  is_default       char(1)         default 'N'                comment '是否默认（Y是 N否）',
  status           char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by        varchar(64)     default ''                 comment '创建者',
  create_time      datetime                                   comment '创建时间',
  update_by        varchar(64)     default ''                 comment '更新者',
  update_time      datetime                                   comment '更新时间',
  remark           varchar(500)    default null               comment '备注',
  primary key (dict_code)
) engine=innodb auto_increment=100 comment = '字典数据表';

insert into sys_dict_data values(1,  1,  '男',       '0',       'sys_user_sex',        '',   '',        'Y', '0', 'admin', sysdate(), '', null, '性别男');
insert into sys_dict_data values(2,  2,  '女',       '1',       'sys_user_sex',        '',   '',        'N', '0', 'admin', sysdate(), '', null, '性别女');
insert into sys_dict_data values(3,  3,  '未知',     '2',       'sys_user_sex',        '',   '',        'N', '0', 'admin', sysdate(), '', null, '性别未知');
insert into sys_dict_data values(4,  1,  '显示',     '0',       'sys_show_hide',       '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '显示菜单');
insert into sys_dict_data values(5,  2,  '隐藏',     '1',       'sys_show_hide',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '隐藏菜单');
insert into sys_dict_data values(6,  1,  '正常',     '0',       'sys_normal_disable',  '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');
insert into sys_dict_data values(7,  2,  '停用',     '1',       'sys_normal_disable',  '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');
insert into sys_dict_data values(8,  1,  '正常',     '0',       'sys_job_status',      '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');
insert into sys_dict_data values(9,  2,  '暂停',     '1',       'sys_job_status',      '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');
insert into sys_dict_data values(10, 1,  '默认',     'DEFAULT', 'sys_job_group',       '',   '',        'Y', '0', 'admin', sysdate(), '', null, '默认分组');
insert into sys_dict_data values(11, 2,  '系统',     'SYSTEM',  'sys_job_group',       '',   '',        'N', '0', 'admin', sysdate(), '', null, '系统分组');
insert into sys_dict_data values(12, 1,  '是',       'Y',       'sys_yes_no',          '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '系统默认是');
insert into sys_dict_data values(13, 2,  '否',       'N',       'sys_yes_no',          '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '系统默认否');
insert into sys_dict_data values(14, 1,  '通知',     '1',       'sys_notice_type',     '',   'warning', 'Y', '0', 'admin', sysdate(), '', null, '通知');
insert into sys_dict_data values(15, 2,  '公告',     '2',       'sys_notice_type',     '',   'success', 'N', '0', 'admin', sysdate(), '', null, '公告');
insert into sys_dict_data values(16, 1,  '正常',     '0',       'sys_notice_status',   '',   'primary', 'Y', '0', 'admin', sysdate(), '', null, '正常状态');
insert into sys_dict_data values(17, 2,  '关闭',     '1',       'sys_notice_status',   '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '关闭状态');
insert into sys_dict_data values(18, 99, '其他',     '0',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '其他操作');
insert into sys_dict_data values(19, 1,  '新增',     '1',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '新增操作');
insert into sys_dict_data values(20, 2,  '修改',     '2',       'sys_oper_type',       '',   'info',    'N', '0', 'admin', sysdate(), '', null, '修改操作');
insert into sys_dict_data values(21, 3,  '删除',     '3',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '删除操作');
insert into sys_dict_data values(22, 4,  '授权',     '4',       'sys_oper_type',       '',   'primary', 'N', '0', 'admin', sysdate(), '', null, '授权操作');
insert into sys_dict_data values(23, 5,  '导出',     '5',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, '导出操作');
insert into sys_dict_data values(24, 6,  '导入',     '6',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, '导入操作');
insert into sys_dict_data values(25, 7,  '强退',     '7',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '强退操作');
insert into sys_dict_data values(26, 8,  '生成代码', '8',       'sys_oper_type',       '',   'warning', 'N', '0', 'admin', sysdate(), '', null, '生成操作');
insert into sys_dict_data values(27, 9,  '清空数据', '9',       'sys_oper_type',       '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '清空操作');
insert into sys_dict_data values(28, 1,  '成功',     '0',       'sys_common_status',   '',   'primary', 'N', '0', 'admin', sysdate(), '', null, '正常状态');
insert into sys_dict_data values(29, 2,  '失败',     '1',       'sys_common_status',   '',   'danger',  'N', '0', 'admin', sysdate(), '', null, '停用状态');


-- ----------------------------
-- 13、参数配置表
-- ----------------------------
drop table if exists sys_config;
create table sys_config (
  config_id         int(5)          not null auto_increment    comment '参数主键',
  config_name       varchar(100)    default ''                 comment '参数名称',
  config_key        varchar(100)    default ''                 comment '参数键名',
  config_value      varchar(500)    default ''                 comment '参数键值',
  config_type       char(1)         default 'N'                comment '系统内置（Y是 N否）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (config_id)
) engine=innodb auto_increment=100 comment = '参数配置表';

insert into sys_config values(1, '主框架页-默认皮肤样式名称',     'sys.index.skinName',               'skin-blue',     'Y', 'admin', sysdate(), '', null, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow' );
insert into sys_config values(2, '用户管理-账号初始密码',         'sys.user.initPassword',            '123456',        'Y', 'admin', sysdate(), '', null, '初始化密码 123456' );
insert into sys_config values(3, '主框架页-侧边栏主题',           'sys.index.sideTheme',              'theme-dark',    'Y', 'admin', sysdate(), '', null, '深色主题theme-dark，浅色主题theme-light' );
insert into sys_config values(4, '账号自助-验证码开关',           'sys.account.captchaEnabled',       'true',          'Y', 'admin', sysdate(), '', null, '是否开启验证码功能（true开启，false关闭）');
insert into sys_config values(5, '账号自助-是否开启用户注册功能', 'sys.account.registerUser',         'true',         'Y', 'admin', sysdate(), '', null, '是否开启注册用户功能（true开启，false关闭）');
insert into sys_config values(6, '用户登录-黑名单列表',           'sys.login.blackIPList',            '',              'Y', 'admin', sysdate(), '', null, '设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）');
insert into sys_config values(7, '用户管理-初始密码修改策略',     'sys.account.initPasswordModify',   '1',             'Y', 'admin', sysdate(), '', null, '0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框');
insert into sys_config values(8, '用户管理-账号密码更新周期',     'sys.account.passwordValidateDays', '0',             'Y', 'admin', sysdate(), '', null, '密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框');


-- ----------------------------
-- 14、系统访问记录
-- ----------------------------
drop table if exists sys_logininfor;
create table sys_logininfor (
  info_id        bigint(20)     not null auto_increment   comment '访问ID',
  user_name      varchar(50)    default ''                comment '用户账号',
  ipaddr         varchar(128)   default ''                comment '登录IP地址',
  login_location varchar(255)   default ''                comment '登录地点',
  browser        varchar(50)    default ''                comment '浏览器类型',
  os             varchar(50)    default ''                comment '操作系统',
  status         char(1)        default '0'               comment '登录状态（0成功 1失败）',
  msg            varchar(255)   default ''                comment '提示消息',
  login_time     datetime                                 comment '访问时间',
  primary key (info_id),
  key idx_sys_logininfor_s  (status),
  key idx_sys_logininfor_lt (login_time)
) engine=innodb auto_increment=100 comment = '系统访问记录';


-- ----------------------------
-- 15、定时任务调度表
-- ----------------------------
drop table if exists sys_job;
create table sys_job (
  job_id              bigint(20)    not null auto_increment    comment '任务ID',
  job_name            varchar(64)   default ''                 comment '任务名称',
  job_group           varchar(64)   default 'DEFAULT'          comment '任务组名',
  invoke_target       varchar(500)  not null                   comment '调用目标字符串',
  cron_expression     varchar(255)  default ''                 comment 'cron执行表达式',
  misfire_policy      varchar(20)   default '3'                comment '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
  concurrent          char(1)       default '1'                comment '是否并发执行（0允许 1禁止）',
  status              char(1)       default '0'                comment '状态（0正常 1暂停）',
  create_by           varchar(64)   default ''                 comment '创建者',
  create_time         datetime                                 comment '创建时间',
  update_by           varchar(64)   default ''                 comment '更新者',
  update_time         datetime                                 comment '更新时间',
  remark              varchar(500)  default ''                 comment '备注信息',
  primary key (job_id, job_name, job_group)
) engine=innodb auto_increment=100 comment = '定时任务调度表';

insert into sys_job values(1, '系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams',        '0/10 * * * * ?', '3', '1', '1', 'admin', sysdate(), '', null, '');
insert into sys_job values(2, '系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(\'ry\')',  '0/15 * * * * ?', '3', '1', '1', 'admin', sysdate(), '', null, '');
insert into sys_job values(3, '系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)',  '0/20 * * * * ?', '3', '1', '1', 'admin', sysdate(), '', null, '');


-- ----------------------------
-- 16、定时任务调度日志表
-- ----------------------------
drop table if exists sys_job_log;
create table sys_job_log (
  job_log_id          bigint(20)     not null auto_increment    comment '任务日志ID',
  job_name            varchar(64)    not null                   comment '任务名称',
  job_group           varchar(64)    not null                   comment '任务组名',
  invoke_target       varchar(500)   not null                   comment '调用目标字符串',
  job_message         varchar(500)                              comment '日志信息',
  status              char(1)        default '0'                comment '执行状态（0正常 1失败）',
  exception_info      varchar(2000)  default ''                 comment '异常信息',
  create_time         datetime                                  comment '创建时间',
  primary key (job_log_id)
) engine=innodb comment = '定时任务调度日志表';


-- ----------------------------
-- 17、通知公告表
-- ----------------------------
drop table if exists sys_notice;
create table sys_notice (
  notice_id         int(4)          not null auto_increment    comment '公告ID',
  notice_title      varchar(50)     not null                   comment '公告标题',
  notice_type       char(1)         not null                   comment '公告类型（1通知 2公告）',
  notice_content    longblob        default null               comment '公告内容',
  status            char(1)         default '0'                comment '公告状态（0正常 1关闭）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(255)    default null               comment '备注',
  primary key (notice_id)
) engine=innodb auto_increment=10 comment = '通知公告表';

-- ----------------------------
-- 初始化-公告信息表数据
-- ----------------------------
insert into sys_notice values('1', '温馨提醒：新版本发布啦', '2', '新版本内容', '0', 'admin', sysdate(), '', null, '管理员');
insert into sys_notice values('2', '维护通知：系统凌晨维护', '1', '维护内容',   '0', 'admin', sysdate(), '', null, '管理员');


-- ----------------------------
-- 18、代码生成业务表
-- ----------------------------
drop table if exists gen_table;
create table gen_table (
  table_id          bigint(20)      not null auto_increment    comment '编号',
  table_name        varchar(200)    default ''                 comment '表名称',
  table_comment     varchar(500)    default ''                 comment '表描述',
  sub_table_name    varchar(64)     default null               comment '关联子表的表名',
  sub_table_fk_name varchar(64)     default null               comment '子表关联的外键名',
  class_name        varchar(100)    default ''                 comment '实体类名称',
  tpl_category      varchar(200)    default 'crud'             comment '使用的模板（crud单表操作 tree树表操作）',
  tpl_web_type      varchar(30)     default ''                 comment '前端模板类型（element-ui模版 element-plus模版）',
  package_name      varchar(100)                               comment '生成包路径',
  module_name       varchar(30)                                comment '生成模块名',
  business_name     varchar(30)                                comment '生成业务名',
  function_name     varchar(50)                                comment '生成功能名',
  function_author   varchar(50)                                comment '生成功能作者',
  gen_type          char(1)         default '0'                comment '生成代码方式（0zip压缩包 1自定义路径）',
  gen_path          varchar(200)    default '/'                comment '生成路径（不填默认项目路径）',
  options           varchar(1000)                              comment '其它生成选项',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (table_id)
) engine=innodb auto_increment=1 comment = '代码生成业务表';


-- ----------------------------
-- 19、代码生成业务表字段
-- ----------------------------
drop table if exists gen_table_column;
create table gen_table_column (
  column_id         bigint(20)      not null auto_increment    comment '编号',
  table_id          bigint(20)                                 comment '归属表编号',
  column_name       varchar(200)                               comment '列名称',
  column_comment    varchar(500)                               comment '列描述',
  column_type       varchar(100)                               comment '列类型',
  java_type         varchar(500)                               comment 'JAVA类型',
  java_field        varchar(200)                               comment 'JAVA字段名',
  is_pk             char(1)                                    comment '是否主键（1是）',
  is_increment      char(1)                                    comment '是否自增（1是）',
  is_required       char(1)                                    comment '是否必填（1是）',
  is_insert         char(1)                                    comment '是否为插入字段（1是）',
  is_edit           char(1)                                    comment '是否编辑字段（1是）',
  is_list           char(1)                                    comment '是否列表字段（1是）',
  is_query          char(1)                                    comment '是否查询字段（1是）',
  query_type        varchar(200)    default 'EQ'               comment '查询方式（等于、不等于、大于、小于、范围）',
  html_type         varchar(200)                               comment '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  dict_type         varchar(200)    default ''                 comment '字典类型',
  sort              int                                        comment '排序',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (column_id)
) engine=innodb auto_increment=1 comment = '代码生成业务表字段';

create table if not exists emp_employee (
                                            employee_id       bigint(20)      not null auto_increment comment '员工ID',
                                            user_id           bigint(20)      default null comment '系统用户ID',
                                            employee_no       varchar(32)     not null comment '员工编号',
                                            employee_name     varchar(30)     not null comment '员工姓名',
                                            gender            char(1)         default '2' comment '性别',
                                            dept_id           bigint(20)      default null comment '部门ID',
                                            post_id           bigint(20)      default null comment '岗位ID',
                                            phone_number      varchar(20)     default '' comment '手机号',
                                            email             varchar(64)     default '' comment '邮箱',
                                            id_card           varchar(32)     default '' comment '身份证号',
                                            entry_date        date            default null comment '入职日期',
                                            regular_date      date            default null comment '转正日期',
                                            departure_date    date            default null comment '离职日期',
                                            status            char(1)         default '1' comment '员工状态（0试用 1在职 2离职）',
                                            base_salary       decimal(10,2)   default 0.00 comment '基础薪资',
                                            education         varchar(32)     default '' comment '学历',
                                            birthday          date            default null comment '生日',
                                            address           varchar(255)    default '' comment '联系地址',
                                            emergency_contact varchar(30)     default '' comment '紧急联系人',
                                            emergency_phone   varchar(20)     default '' comment '紧急联系电话',
                                            archive_files     varchar(1000)   default '' comment '电子档案',
                                            intro             varchar(500)    default '' comment '简介',
                                            create_by         varchar(64)     default '' comment '创建者',
                                            create_time       datetime        default null comment '创建时间',
                                            update_by         varchar(64)     default '' comment '更新者',
                                            update_time       datetime        default null comment '更新时间',
                                            remark            varchar(500)    default null comment '备注',
                                            primary key (employee_id),
                                            unique key uk_emp_employee_no (employee_no),
                                            unique key uk_emp_employee_user (user_id)
) engine=innodb auto_increment=100 comment = '员工档案表';

create table if not exists emp_attendance (
                                              attendance_id       bigint(20)    not null auto_increment comment '考勤ID',
                                              employee_id         bigint(20)    not null comment '员工ID',
                                              attendance_date     date          not null comment '考勤日期',
                                              check_in_time       datetime      default null comment '上班打卡',
                                              check_out_time      datetime      default null comment '下班打卡',
                                              status              char(1)       default '0' comment '考勤状态（0正常 1迟到 2早退 3缺勤 4请假）',
                                              late_minutes        int(11)       default 0 comment '迟到分钟',
                                              early_leave_minutes int(11)       default 0 comment '早退分钟',
                                              overtime_hours      decimal(6,2)  default 0.00 comment '加班时长',
                                              work_hours          decimal(6,2)  default 0.00 comment '工作时长',
                                              source              varchar(20)   default 'system' comment '来源',
                                              create_by           varchar(64)   default '' comment '创建者',
                                              create_time         datetime      default null comment '创建时间',
                                              update_by           varchar(64)   default '' comment '更新者',
                                              update_time         datetime      default null comment '更新时间',
                                              remark              varchar(500)  default null comment '备注',
                                              primary key (attendance_id),
                                              unique key uk_emp_attendance_day (employee_id, attendance_date)
) engine=innodb auto_increment=1000 comment = '员工考勤表';

create table if not exists emp_leave (
                                         leave_id         bigint(20)      not null auto_increment comment '请假ID',
                                         employee_id      bigint(20)      not null comment '员工ID',
                                         leave_type       char(1)         default '1' comment '请假类型',
                                         start_time       datetime        not null comment '开始时间',
                                         end_time         datetime        not null comment '结束时间',
                                         leave_days       decimal(5,2)    default 0.00 comment '请假天数',
                                         reason           varchar(500)    default '' comment '请假原因',
                                         status           char(1)         default '0' comment '审批状态（0待审批 1通过 2驳回 3撤销）',
                                         approver_id      bigint(20)      default null comment '审批人ID',
                                         approver_name    varchar(30)     default '' comment '审批人',
                                         approve_time     datetime        default null comment '审批时间',
                                         approve_remark   varchar(500)    default '' comment '审批备注',
                                         create_by        varchar(64)     default '' comment '创建者',
                                         create_time      datetime        default null comment '创建时间',
                                         update_by        varchar(64)     default '' comment '更新者',
                                         update_time      datetime        default null comment '更新时间',
                                         remark           varchar(500)    default null comment '备注',
                                         primary key (leave_id)
) engine=innodb auto_increment=1000 comment = '员工请假表';

create table if not exists emp_salary (
                                          salary_id         bigint(20)      not null auto_increment comment '薪资ID',
                                          employee_id       bigint(20)      not null comment '员工ID',
                                          salary_month      varchar(7)      not null comment '薪资月份',
                                          base_salary       decimal(10,2)   default 0.00 comment '基础薪资',
                                          attendance_days   int(11)         default 0 comment '出勤天数',
                                          leave_days        decimal(5,2)    default 0.00 comment '请假天数',
                                          overtime_hours    decimal(6,2)    default 0.00 comment '加班时长',
                                          attendance_bonus  decimal(10,2)   default 0.00 comment '出勤奖金',
                                          leave_deduction   decimal(10,2)   default 0.00 comment '请假扣款',
                                          overtime_pay      decimal(10,2)   default 0.00 comment '加班工资',
                                          should_salary     decimal(10,2)   default 0.00 comment '应发工资',
                                          actual_salary     decimal(10,2)   default 0.00 comment '实发工资',
                                          status            char(1)         default '0' comment '发放状态（0待发放 1已发放）',
                                          issue_date        datetime        default null comment '发放时间',
                                          create_by         varchar(64)     default '' comment '创建者',
                                          create_time       datetime        default null comment '创建时间',
                                          update_by         varchar(64)     default '' comment '更新者',
                                          update_time       datetime        default null comment '更新时间',
                                          remark            varchar(500)    default null comment '备注',
                                          primary key (salary_id),
                                          unique key uk_emp_salary_month (employee_id, salary_month)
) engine=innodb auto_increment=1000 comment = '员工薪资表';

create table if not exists emp_suggestion (
                                              suggestion_id    bigint(20)      not null auto_increment comment '建议ID',
                                              employee_id      bigint(20)      not null comment '员工ID',
                                              suggestion_type  char(1)         default '1' comment '建议类型',
                                              title            varchar(100)    not null comment '建议标题',
                                              content          varchar(1000)   default '' comment '建议内容',
                                              images           varchar(1000)   default '' comment '图片',
                                              status           char(1)         default '0' comment '状态（0待处理 1已回复 2已关闭）',
                                              reply_content    varchar(1000)   default '' comment '回复内容',
                                              reply_by         varchar(64)     default '' comment '回复人',
                                              reply_time       datetime        default null comment '回复时间',
                                              create_by        varchar(64)     default '' comment '创建者',
                                              create_time      datetime        default null comment '创建时间',
                                              update_by        varchar(64)     default '' comment '更新者',
                                              update_time      datetime        default null comment '更新时间',
                                              remark           varchar(500)    default null comment '备注',
                                              primary key (suggestion_id)
) engine=innodb auto_increment=1000 comment = '员工建议表';

create table if not exists emp_meeting (
                                           meeting_id       bigint(20)      not null auto_increment comment '会议ID',
                                           employee_id      bigint(20)      not null comment '员工ID',
                                           subject          varchar(100)    not null comment '会议主题',
                                           meeting_date     date            not null comment '会议日期',
                                           start_time       varchar(8)      not null comment '开始时间',
                                           end_time         varchar(8)      not null comment '结束时间',
                                           meeting_room     varchar(50)     not null comment '会议室',
                                           attendee_names   varchar(255)    default '' comment '参会人员',
                                           meeting_link     varchar(255)    default '' comment '会议链接',
                                           content          varchar(1000)   default '' comment '会议说明',
                                           status           char(1)         default '0' comment '状态（0待审批 1已通过 2已驳回 3已完成 4已取消）',
                                           approve_remark   varchar(500)    default '' comment '审批备注',
                                           approved_by      varchar(64)     default '' comment '审批人',
                                           approved_time    datetime        default null comment '审批时间',
                                           create_by        varchar(64)     default '' comment '创建者',
                                           create_time      datetime        default null comment '创建时间',
                                           update_by        varchar(64)     default '' comment '更新者',
                                           update_time      datetime        default null comment '更新时间',
                                           remark           varchar(500)    default null comment '备注',
                                           primary key (meeting_id)
) engine=innodb auto_increment=1000 comment = '会议预约表';

delete from sys_dict_data where dict_type in (
                                              'emp_employee_status','emp_attendance_status','emp_leave_type','emp_leave_status',
                                              'emp_salary_status','emp_suggestion_type','emp_suggestion_status','emp_meeting_status'
    );
delete from sys_dict_type where dict_type in (
                                              'emp_employee_status','emp_attendance_status','emp_leave_type','emp_leave_status',
                                              'emp_salary_status','emp_suggestion_type','emp_suggestion_status','emp_meeting_status'
    );

insert into sys_dict_type values(30, '员工状态', 'emp_employee_status', '0', 'admin', sysdate(), '', null, '员工状态列表');
insert into sys_dict_type values(31, '考勤状态', 'emp_attendance_status', '0', 'admin', sysdate(), '', null, '考勤状态列表');
insert into sys_dict_type values(32, '请假类型', 'emp_leave_type', '0', 'admin', sysdate(), '', null, '请假类型列表');
insert into sys_dict_type values(33, '请假状态', 'emp_leave_status', '0', 'admin', sysdate(), '', null, '请假状态列表');
insert into sys_dict_type values(34, '薪资状态', 'emp_salary_status', '0', 'admin', sysdate(), '', null, '薪资状态列表');
insert into sys_dict_type values(35, '建议类型', 'emp_suggestion_type', '0', 'admin', sysdate(), '', null, '建议类型列表');
insert into sys_dict_type values(36, '建议状态', 'emp_suggestion_status', '0', 'admin', sysdate(), '', null, '建议状态列表');
insert into sys_dict_type values(37, '会议状态', 'emp_meeting_status', '0', 'admin', sysdate(), '', null, '会议状态列表');

insert into sys_dict_data values(100, 1, '试用', '0', 'emp_employee_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '员工状态-试用');
insert into sys_dict_data values(101, 2, '在职', '1', 'emp_employee_status', '', 'success', 'Y', '0', 'admin', sysdate(), '', null, '员工状态-在职');
insert into sys_dict_data values(102, 3, '离职', '2', 'emp_employee_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '员工状态-离职');
insert into sys_dict_data values(103, 1, '正常', '0', 'emp_attendance_status', '', 'success', 'Y', '0', 'admin', sysdate(), '', null, '考勤状态-正常');
insert into sys_dict_data values(104, 2, '迟到', '1', 'emp_attendance_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '考勤状态-迟到');
insert into sys_dict_data values(105, 3, '早退', '2', 'emp_attendance_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '考勤状态-早退');
insert into sys_dict_data values(106, 4, '缺勤', '3', 'emp_attendance_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '考勤状态-缺勤');
insert into sys_dict_data values(107, 5, '请假', '4', 'emp_attendance_status', '', 'info', 'N', '0', 'admin', sysdate(), '', null, '考勤状态-请假');
insert into sys_dict_data values(108, 1, '事假', '1', 'emp_leave_type', '', 'warning', 'Y', '0', 'admin', sysdate(), '', null, '请假类型-事假');
insert into sys_dict_data values(109, 2, '病假', '2', 'emp_leave_type', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '请假类型-病假');
insert into sys_dict_data values(110, 3, '年假', '3', 'emp_leave_type', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '请假类型-年假');
insert into sys_dict_data values(111, 4, '调休', '4', 'emp_leave_type', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '请假类型-调休');
insert into sys_dict_data values(112, 1, '待审批', '0', 'emp_leave_status', '', 'warning', 'Y', '0', 'admin', sysdate(), '', null, '请假状态-待审批');
insert into sys_dict_data values(113, 2, '已通过', '1', 'emp_leave_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '请假状态-已通过');
insert into sys_dict_data values(114, 3, '已驳回', '2', 'emp_leave_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '请假状态-已驳回');
insert into sys_dict_data values(115, 4, '已撤销', '3', 'emp_leave_status', '', 'info', 'N', '0', 'admin', sysdate(), '', null, '请假状态-已撤销');
insert into sys_dict_data values(116, 1, '待发放', '0', 'emp_salary_status', '', 'warning', 'Y', '0', 'admin', sysdate(), '', null, '薪资状态-待发放');
insert into sys_dict_data values(117, 2, '已发放', '1', 'emp_salary_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '薪资状态-已发放');
insert into sys_dict_data values(118, 1, '流程建议', '1', 'emp_suggestion_type', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '建议类型-流程');
insert into sys_dict_data values(119, 2, '福利建议', '2', 'emp_suggestion_type', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '建议类型-福利');
insert into sys_dict_data values(120, 3, '系统建议', '3', 'emp_suggestion_type', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '建议类型-系统');
insert into sys_dict_data values(121, 4, '其他建议', '4', 'emp_suggestion_type', '', 'info', 'N', '0', 'admin', sysdate(), '', null, '建议类型-其他');
insert into sys_dict_data values(122, 1, '待处理', '0', 'emp_suggestion_status', '', 'warning', 'Y', '0', 'admin', sysdate(), '', null, '建议状态-待处理');
insert into sys_dict_data values(123, 2, '已回复', '1', 'emp_suggestion_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '建议状态-已回复');
insert into sys_dict_data values(124, 3, '已关闭', '2', 'emp_suggestion_status', '', 'info', 'N', '0', 'admin', sysdate(), '', null, '建议状态-已关闭');
insert into sys_dict_data values(125, 1, '待审批', '0', 'emp_meeting_status', '', 'warning', 'Y', '0', 'admin', sysdate(), '', null, '会议状态-待审批');
insert into sys_dict_data values(126, 2, '已通过', '1', 'emp_meeting_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '会议状态-已通过');
insert into sys_dict_data values(127, 3, '已驳回', '2', 'emp_meeting_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', null, '会议状态-已驳回');
insert into sys_dict_data values(128, 4, '已完成', '3', 'emp_meeting_status', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '会议状态-已完成');
insert into sys_dict_data values(129, 5, '已取消', '4', 'emp_meeting_status', '', 'info', 'N', '0', 'admin', sysdate(), '', null, '会议状态-已取消');

delete from sys_role where role_id = 3;
insert into sys_role values('3', '员工角色', 'employee', 3, 5, 1, 1, '0', '0', 'admin', sysdate(), '', null, '普通员工门户角色');
delete from sys_user_role where user_id = 2 and role_id in (2, 3);
insert into sys_user_role values ('2', '3');
delete from sys_role_menu where role_id = 3;

delete from sys_role_menu where menu_id between 2000 and 2199;
delete from sys_menu where menu_id between 2000 and 2199;

insert into sys_menu values('2000', '人事管理', '0', '4', 'employee', '', '', '', 1, 0, 'M', '0', '0', '', 'peoples', 'admin', sysdate(), '', null, '人事管理目录');
# insert into sys_menu values('2001', '数据看板', '2000', '1', 'dashboard', 'employee/dashboard/index', '', '', 1, 0, 'C', '0', '0', 'employee:dashboard:query', 'dashboard', 'admin', sysdate(), '', null, '员工数据看板');
# insert into sys_menu values('2002', '个人信息管理', '2000', '2', 'profile', 'employee/profile/index', '', '', 1, 0, 'C', '0', '0', 'employee:profile:query', 'user', 'admin', sysdate(), '', null, '个人信息菜单');
insert into sys_menu values('2003', '员工管理', '2000', '3', 'archive', 'employee/archive/index', '', '', 1, 0, 'C', '0', '0', 'employee:archive:list', 'user', 'admin', sysdate(), '', null, '员工档案菜单');
insert into sys_menu values('2004', '考勤管理', '2000', '4', 'attendance', 'employee/attendance/index', '', '', 1, 0, 'C', '0', '0', 'employee:attendance:list', 'date', 'admin', sysdate(), '', null, '考勤管理菜单');
insert into sys_menu values('2005', '薪资管理', '2000', '5', 'salary', 'employee/salary/index', '', '', 1, 0, 'C', '0', '0', 'employee:salary:list', 'money', 'admin', sysdate(), '', null, '薪资管理菜单');
insert into sys_menu values('2006', '建议管理', '2000', '6', 'suggestion', 'employee/suggestion/index', '', '', 1, 0, 'C', '0', '0', 'employee:suggestion:list', 'message', 'admin', sysdate(), '', null, '建议管理菜单');
insert into sys_menu values('2007', '公告管理', '2000', '7', 'notice', 'system/notice/index', '', '', 1, 0, 'C', '0', '0', 'system:notice:list', 'message', 'admin', sysdate(), '', null, '公告管理菜单');
# insert into sys_menu values('2008', '部门类型管理', '2000', '8', 'deptType', 'system/dept/index', '', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin', sysdate(), '', null, '部门类型管理菜单');
# insert into sys_menu values('2009', '职位类型管理', '2000', '9', 'postType', 'system/post/index', '', '', 1, 0, 'C', '0', '0', 'system:post:list', 'post', 'admin', sysdate(), '', null, '职位类型管理菜单');
insert into sys_menu values('2010', '会议管理', '2000', '10', 'meeting', 'employee/meeting/index', '', '', 1, 0, 'C', '0', '0', 'employee:meeting:list', 'date', 'admin', sysdate(), '', null, '会议管理菜单');

insert into sys_menu values('2101', '档案查询', '2003', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:archive:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2102', '档案新增', '2003', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:archive:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2103', '档案修改', '2003', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:archive:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2104', '档案删除', '2003', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:archive:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2105', '档案导出', '2003', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:archive:export', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2106', '档案导入', '2003', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:archive:import', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2111', '考勤查询', '2004', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:attendance:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2112', '考勤新增', '2004', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:attendance:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2113', '考勤修改', '2004', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:attendance:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2114', '考勤删除', '2004', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:attendance:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2115', '考勤导出', '2004', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:attendance:export', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2121', '请假查询', '2004', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:leave:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2122', '请假审批', '2004', '7', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:leave:approve', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2123', '请假删除', '2004', '8', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:leave:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2124', '请假导出', '2004', '9', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:leave:export', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2131', '薪资查询', '2005', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:salary:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2132', '薪资修改', '2005', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:salary:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2133', '薪资删除', '2005', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:salary:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2134', '薪资导出', '2005', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:salary:export', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2135', '薪资生成', '2005', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:salary:generate', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2136', '薪资发放', '2005', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:salary:issue', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2141', '建议查询', '2006', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:suggestion:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2142', '建议回复', '2006', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:suggestion:reply', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2143', '建议删除', '2006', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:suggestion:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2151', '会议查询', '2010', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:meeting:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2152', '会议修改', '2010', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:meeting:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2153', '会议审批', '2010', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:meeting:review', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2154', '会议删除', '2010', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:meeting:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2155', '会议导出', '2010', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:meeting:export', '#', 'admin', sysdate(), '', null, '');

delete from emp_employee;
insert into emp_employee (employee_id, user_id, employee_no, employee_name, gender, dept_id, post_id, phone_number, email, id_card, entry_date, regular_date, departure_date, status, base_salary, education, birthday, address, emergency_contact, emergency_phone, archive_files, intro, create_by, create_time, remark)
values
    (100, 1, 'EMP001', '系统管理员', '1', 103, 1, '15888888888', 'admin@163.com', '430100199001011234', '2024-01-01', '2024-04-01', null, '1', 18000.00, '本科', '1990-01-01', '深圳南山区科技园', '李总监', '13800000001', '', '负责系统统筹与审批', 'admin', sysdate(), '管理员档案'),
    (101, 2, 'EMP002', '若依测试员', '1', 105, 4, '15666666666', 'ry@qq.com', '430100199505061111', '2025-06-01', '2025-09-01', null, '1', 8500.00, '本科', '1995-05-06', '长沙岳麓区梅溪湖', '张同学', '13800000002', '', '负责测试与员工门户演示', 'admin', sysdate(), '演示员工档案');

delete from emp_attendance;
insert into emp_attendance (attendance_id, employee_id, attendance_date, check_in_time, check_out_time, status, late_minutes, early_leave_minutes, overtime_hours, work_hours, source, create_by, create_time, remark)
values
    (1000, 101, '2026-03-10', '2026-03-10 09:05:00', '2026-03-10 18:20:00', '1', 5, 0, 0.33, 9.25, 'portal', 'ry', sysdate(), '常规打卡'),
    (1001, 101, '2026-03-11', '2026-03-11 08:58:00', '2026-03-11 18:10:00', '0', 0, 0, 0.17, 9.20, 'portal', 'ry', sysdate(), '正常出勤'),
    (1002, 100, '2026-03-11', '2026-03-11 08:45:00', '2026-03-11 18:30:00', '0', 0, 0, 0.50, 9.75, 'system', 'admin', sysdate(), '管理员出勤');

delete from emp_leave;
insert into emp_leave (leave_id, employee_id, leave_type, start_time, end_time, leave_days, reason, status, approver_id, approver_name, approve_time, approve_remark, create_by, create_time, remark)
values
    (1000, 101, '3', '2026-03-14 09:00:00', '2026-03-14 18:00:00', 1.00, '调休处理个人事务', '0', null, '', null, '', 'ry', sysdate(), '待审批年假'),
    (1001, 101, '2', '2026-03-03 09:00:00', '2026-03-03 18:00:00', 1.00, '身体不适', '1', 1, 'admin', sysdate(), '同意', 'ry', sysdate(), '已审批病假');

delete from emp_salary;
insert into emp_salary (salary_id, employee_id, salary_month, base_salary, attendance_days, leave_days, overtime_hours, attendance_bonus, leave_deduction, overtime_pay, should_salary, actual_salary, status, issue_date, create_by, create_time, remark)
values
    (1000, 101, '2026-03', 8500.00, 2, 1.00, 0.50, 20.00, 390.80, 15.00, 8144.20, 8144.20, '0', null, 'admin', sysdate(), '演示薪资');

delete from emp_suggestion;
insert into emp_suggestion (suggestion_id, employee_id, suggestion_type, title, content, images, status, reply_content, reply_by, reply_time, create_by, create_time, remark)
values
    (1000, 101, '1', '优化考勤导出模板', '建议考勤导出增加部门和审批信息，方便月底汇总。', '', '1', '已纳入三月份版本优化计划。', 'admin', sysdate(), 'ry', sysdate(), '演示建议');

delete from emp_meeting;
insert into emp_meeting (meeting_id, employee_id, subject, meeting_date, start_time, end_time, meeting_room, attendee_names, meeting_link, content, status, approve_remark, approved_by, approved_time, create_by, create_time, remark)
values
    (1000, 101, '测试周会', '2026-03-15', '14:00', '15:00', '线上会议室A', 'ry,admin', 'https://meeting.example.com/test-weekly', '每周测试计划同步', '1', '按时参会', 'admin', sysdate(), 'ry', sysdate(), '演示会议'),
    (1001, 101, '员工建议讨论会', '2026-03-16', '10:00', '11:00', '线上会议室B', 'ry', 'https://meeting.example.com/idea', '讨论建议系统迭代方向', '0', '', '', null, 'ry', sysdate(), '待审批会议');

-- 员工系统索引补丁
-- 说明：
-- 1. 不修改原始 SQL，只补充索引与唯一约束
-- 2. 执行前建议先检查是否存在重复数据，尤其是薪资与考勤
-- 3. 适用于 MySQL / MariaDB

-- 建议先人工排查以下重复数据（如结果不为空，请先清理后再执行唯一索引）
-- select employee_id, attendance_date, count(*) from emp_attendance group by employee_id, attendance_date having count(*) > 1;
-- select employee_id, salary_month, count(*) from emp_salary group by employee_id, salary_month having count(*) > 1;
-- select user_id, count(*) from emp_employee where user_id is not null group by user_id having count(*) > 1;

SET @db_name = DATABASE();

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_attendance'
              AND index_name = 'uk_emp_attendance_day'
        ),
        'SELECT ''uk_emp_attendance_day exists''',
        'ALTER TABLE emp_attendance ADD UNIQUE INDEX uk_emp_attendance_day (employee_id, attendance_date)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_salary'
              AND index_name = 'uk_emp_salary_month'
        ),
        'SELECT ''uk_emp_salary_month exists''',
        'ALTER TABLE emp_salary ADD UNIQUE INDEX uk_emp_salary_month (employee_id, salary_month)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_employee'
              AND index_name = 'uk_emp_employee_user'
        ),
        'SELECT ''uk_emp_employee_user exists''',
        'ALTER TABLE emp_employee ADD UNIQUE INDEX uk_emp_employee_user (user_id)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_employee'
              AND index_name = 'idx_emp_employee_dept_status'
        ),
        'SELECT ''idx_emp_employee_dept_status exists''',
        'CREATE INDEX idx_emp_employee_dept_status ON emp_employee (dept_id, status)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_attendance'
              AND index_name = 'idx_emp_attendance_month_status'
        ),
        'SELECT ''idx_emp_attendance_month_status exists''',
        'CREATE INDEX idx_emp_attendance_month_status ON emp_attendance (attendance_date, status, employee_id)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_leave'
              AND index_name = 'idx_emp_leave_employee_status_time'
        ),
        'SELECT ''idx_emp_leave_employee_status_time exists''',
        'CREATE INDEX idx_emp_leave_employee_status_time ON emp_leave (employee_id, status, start_time, end_time)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_leave'
              AND index_name = 'idx_emp_leave_start_time'
        ),
        'SELECT ''idx_emp_leave_start_time exists''',
        'CREATE INDEX idx_emp_leave_start_time ON emp_leave (start_time)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_salary'
              AND index_name = 'idx_emp_salary_month_status'
        ),
        'SELECT ''idx_emp_salary_month_status exists''',
        'CREATE INDEX idx_emp_salary_month_status ON emp_salary (salary_month, status, employee_id)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_suggestion'
              AND index_name = 'idx_emp_suggestion_employee_status_time'
        ),
        'SELECT ''idx_emp_suggestion_employee_status_time exists''',
        'CREATE INDEX idx_emp_suggestion_employee_status_time ON emp_suggestion (employee_id, status, create_time)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_meeting'
              AND index_name = 'idx_emp_meeting_room_schedule'
        ),
        'SELECT ''idx_emp_meeting_room_schedule exists''',
        'CREATE INDEX idx_emp_meeting_room_schedule ON emp_meeting (meeting_date, meeting_room, status, start_time, end_time)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF (
        EXISTS (
            SELECT 1
            FROM information_schema.statistics
            WHERE table_schema = @db_name
              AND table_name = 'emp_meeting'
              AND index_name = 'idx_emp_meeting_employee_date'
        ),
        'SELECT ''idx_emp_meeting_employee_date exists''',
        'CREATE INDEX idx_emp_meeting_employee_date ON emp_meeting (employee_id, meeting_date, status)'
           );
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

delete from sys_menu
where menu_id in ('2161', '2162', '2163', '2164', '2165', '2166')
   or perms in (
                'employee:leave:add',
                'employee:leave:edit',
                'employee:salary:add',
                'employee:suggestion:add',
                'employee:suggestion:edit',
                'employee:meeting:add'
    );

insert into sys_menu values('2161', '请假新增', '2004', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:leave:add', '#', 'admin', sysdate(), '', null, '后台请假新增权限');
insert into sys_menu values('2162', '请假修改', '2004', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:leave:edit', '#', 'admin', sysdate(), '', null, '后台请假修改权限');
insert into sys_menu values('2163', '薪资新增', '2005', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:salary:add', '#', 'admin', sysdate(), '', null, '后台薪资新增权限');
insert into sys_menu values('2164', '建议新增', '2006', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:suggestion:add', '#', 'admin', sysdate(), '', null, '后台建议新增权限');
insert into sys_menu values('2165', '建议修改', '2006', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:suggestion:edit', '#', 'admin', sysdate(), '', null, '后台建议修改权限');
insert into sys_menu values('2166', '会议新增', '2010', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'employee:meeting:add', '#', 'admin', sysdate(), '', null, '后台会议新增权限');

START TRANSACTION;

UPDATE sys_user
SET nick_name = '李威',
    remark = '演示员工-研发'
WHERE user_id = 11;

UPDATE sys_user
SET nick_name = '孙冉',
    remark = '演示员工-市场'
WHERE user_id = 12;

UPDATE sys_user
SET nick_name = '何敏',
    remark = '演示员工-财务'
WHERE user_id = 13;

UPDATE sys_user
SET nick_name = '周凯',
    remark = '演示员工-运维'
WHERE user_id = 14;

UPDATE emp_employee
SET employee_name = '李威',
    address = '深圳市南山区科技园',
    emergency_contact = '李建国',
    archive_files = '/profile/upload/2026/03/15/data_1773483084619_20260315122703A001.xlsx',
    intro = '研发骨干员工，用于员工门户与审批流程演示。',
    remark = '演示员工-研发'
WHERE employee_id = 102;

UPDATE emp_employee
SET employee_name = '孙冉',
    address = '深圳市福田区数字产业园',
    emergency_contact = '孙海',
    intro = '市场员工示例，用于普通预约和建议流程测试。',
    remark = '演示员工-市场'
WHERE employee_id = 103;

UPDATE emp_employee
SET employee_name = '何敏',
    address = '长沙市梅溪湖国际新城',
    emergency_contact = '何建华',
    archive_files = '/profile/upload/2026/03/15/data_1773483084619_20260315122703A001.xlsx',
    intro = '财务试用期员工，用于待审批与试用状态场景测试。',
    remark = '演示员工-财务'
WHERE employee_id = 104;

UPDATE emp_employee
SET employee_name = '周凯',
    address = '深圳市宝安区航城大道',
    emergency_contact = '周建成',
    intro = '离职员工示例，用于历史记录与离职场景测试。',
    remark = '演示员工-运维离职'
WHERE employee_id = 105;

UPDATE emp_attendance
SET remark = '冲刺支持'
WHERE attendance_id = 1100;

UPDATE emp_attendance
SET remark = '晨会后迟到'
WHERE attendance_id = 1101;

UPDATE emp_attendance
SET remark = '版本发布日'
WHERE attendance_id = 1102;

UPDATE emp_attendance
SET remark = '提前离岗'
WHERE attendance_id = 1103;

UPDATE emp_attendance
SET remark = '正常出勤'
WHERE attendance_id = 1104;

UPDATE emp_attendance
SET remark = '地铁晚点'
WHERE attendance_id = 1105;

UPDATE emp_attendance
SET remark = '活动复盘'
WHERE attendance_id = 1106;

UPDATE emp_attendance
SET remark = '正常出勤'
WHERE attendance_id = 1107;

UPDATE emp_attendance
SET remark = '试用期考勤'
WHERE attendance_id = 1108;

UPDATE emp_attendance
SET remark = '请假一天'
WHERE attendance_id = 1109;

UPDATE emp_attendance
SET remark = '返岗上班'
WHERE attendance_id = 1110;

UPDATE emp_attendance
SET remark = '财务月结'
WHERE attendance_id = 1111;

UPDATE emp_attendance
SET remark = '离职前出勤'
WHERE attendance_id = 1112;

UPDATE emp_attendance
SET remark = '离职前出勤'
WHERE attendance_id = 1113;

UPDATE emp_leave
SET reason = '证件续期办理',
    approve_remark = '',
    remark = '待审批年假'
WHERE leave_id = 1100;

UPDATE emp_leave
SET reason = '处理家庭事务',
    approve_remark = '同意请假',
    remark = '已通过事假'
WHERE leave_id = 1101;

UPDATE emp_leave
SET reason = '发热就诊',
    approve_remark = '注意休息',
    remark = '已通过病假'
WHERE leave_id = 1102;

UPDATE emp_leave
SET reason = '续签租房合同',
    approve_remark = '',
    remark = '待审批半天请假'
WHERE leave_id = 1103;

UPDATE emp_leave
SET reason = '复查体检',
    approve_remark = '同意请假',
    remark = '病假示例'
WHERE leave_id = 1104;

UPDATE emp_leave
SET reason = '离职交接处理',
    approve_remark = '交接期需在岗',
    remark = '被驳回年假'
WHERE leave_id = 1105;

UPDATE emp_salary
SET remark = '研发二月工资'
WHERE salary_id = 1100;

UPDATE emp_salary
SET remark = '研发三月待发工资'
WHERE salary_id = 1101;

UPDATE emp_salary
SET remark = '市场二月工资'
WHERE salary_id = 1102;

UPDATE emp_salary
SET remark = '市场三月待发工资'
WHERE salary_id = 1103;

UPDATE emp_salary
SET remark = '财务二月工资'
WHERE salary_id = 1104;

UPDATE emp_salary
SET remark = '财务三月待发工资'
WHERE salary_id = 1105;

UPDATE emp_salary
SET remark = '运维离职结算工资'
WHERE salary_id = 1106;

UPDATE emp_suggestion
SET title = '增加考勤异常原因字段',
    content = '建议在迟到和早退记录中增加原因说明字段，方便主管审核。',
    reply_content = '已纳入下一轮迭代计划。',
    remark = '流程优化建议'
WHERE suggestion_id = 1100;

UPDATE emp_suggestion
SET title = '首页增加项目看板快捷入口',
    content = '研发员工希望在门户首页直达本周项目看板，提高查看效率。',
    reply_content = '',
    remark = '系统功能建议'
WHERE suggestion_id = 1101;

UPDATE emp_suggestion
SET title = '每周补充水果和咖啡',
    content = '建议每周三固定提供水果和咖啡，提升团队福利体验。',
    reply_content = '本季度预算暂时无法覆盖。',
    remark = '福利建议'
WHERE suggestion_id = 1102;

UPDATE emp_suggestion
SET title = '会议状态增加颜色区分',
    content = '建议对待审批、已通过、已完成的会议状态使用不同颜色显示。',
    reply_content = '前端调整已排期处理。',
    remark = '界面优化建议'
WHERE suggestion_id = 1103;

UPDATE emp_suggestion
SET title = '报销附件支持拖拽上传',
    content = '财务经常需要一次上传多份附件，建议支持拖拽上传。',
    reply_content = '',
    remark = '财务流程建议'
WHERE suggestion_id = 1104;

UPDATE emp_suggestion
SET title = '统一离职交接清单模板',
    content = '建议由人事维护统一的离职交接清单模板，避免交接遗漏。',
    reply_content = '该事项已转交人事团队处理。',
    remark = '离职流程建议'
WHERE suggestion_id = 1105;

UPDATE emp_meeting
SET subject = '研发迭代评审会',
    meeting_room = 'A-301会议室',
    attendee_names = '李威、admin、若依',
    content = '评审版本3.4剩余任务与测试排期。',
    approve_remark = '已通过审批',
    remark = '研发会议'
WHERE meeting_id = 1100;

UPDATE emp_meeting
SET subject = '跨部门需求同步会',
    meeting_room = '线上会议室A',
    attendee_names = '李威、孙冉',
    content = '同步活动页面字段和跟踪需求。',
    approve_remark = '',
    remark = '待审批会议'
WHERE meeting_id = 1101;

UPDATE emp_meeting
SET subject = '市场活动复盘会',
    meeting_room = 'B-201会议室',
    attendee_names = '孙冉、admin',
    content = '复盘三月上半月活动转化数据。',
    approve_remark = '会议室已预留',
    remark = '市场会议'
WHERE meeting_id = 1102;

UPDATE emp_meeting
SET subject = '品牌周例会',
    meeting_room = '线上会议室B',
    attendee_names = '孙冉',
    content = '同步下周内容发布节奏。',
    approve_remark = '',
    remark = '待审批周会'
WHERE meeting_id = 1103;

UPDATE emp_meeting
SET subject = '财务月中核对会',
    meeting_room = 'C-102会议室',
    attendee_names = '何敏、admin',
    content = '核对三月上旬差旅与采购报销单据。',
    approve_remark = '请准时参加',
    remark = '财务会议'
WHERE meeting_id = 1104;

UPDATE emp_meeting
SET subject = '档案规范培训会',
    meeting_room = '线上会议室C',
    attendee_names = '何敏、李威、孙冉',
    content = '培训档案命名规则和附件提交流程。',
    approve_remark = '',
    remark = '培训会议'
WHERE meeting_id = 1105;

UPDATE emp_meeting
SET subject = '运维交接收尾会',
    meeting_room = '机房值守区',
    attendee_names = '周凯、admin',
    content = '确认最终系统交接和账号回收任务。',
    approve_remark = '交接已完成',
    remark = '已完成会议'
WHERE meeting_id = 1106;

UPDATE emp_meeting
SET subject = '备机房巡检会',
    meeting_room = 'D-101会议室',
    attendee_names = '周凯',
    content = '原定巡检安排因离职交接取消。',
    approve_remark = '因交接计划取消',
    remark = '已取消会议'
WHERE meeting_id = 1107;

COMMIT;

START TRANSACTION;

-- 登录账号与密码
-- emp_liwei   / admin123
-- emp_sunran  / admin123
-- emp_hemin   / admin123
-- emp_zhoukai / admin123
INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, update_by, update_time, remark)
SELECT 3, '员工角色', 'employee', 3, 5, 1, 1, '0', '0', 'admin', SYSDATE(), '', NULL, '普通员工门户角色'
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role WHERE role_id = 3
);

-- 清理本批测试数据，支持重复执行
DELETE FROM emp_meeting WHERE meeting_id BETWEEN 1100 AND 1107 OR employee_id IN (102, 103, 104, 105);
DELETE FROM emp_suggestion WHERE suggestion_id BETWEEN 1100 AND 1105 OR employee_id IN (102, 103, 104, 105);
DELETE FROM emp_salary WHERE salary_id BETWEEN 1100 AND 1106 OR employee_id IN (102, 103, 104, 105);
DELETE FROM emp_leave WHERE leave_id BETWEEN 1100 AND 1105 OR employee_id IN (102, 103, 104, 105);
DELETE FROM emp_attendance WHERE attendance_id BETWEEN 1100 AND 1113 OR employee_id IN (102, 103, 104, 105);
DELETE FROM emp_employee WHERE employee_id IN (102, 103, 104, 105) OR user_id IN (11, 12, 13, 14);
DELETE FROM sys_user_post WHERE user_id IN (11, 12, 13, 14);
DELETE FROM sys_user_role WHERE user_id IN (11, 12, 13, 14);
DELETE FROM sys_user WHERE user_id IN (11, 12, 13, 14);

-- 员工用户
INSERT INTO sys_user
VALUES
    (11, 103, 'emp_liwei', '李威', '00', 'liwei@test.local', '13900000011', '0', '/profile/avatar/2026/03/15/2af222f65884486aa58bd4c98768c265.png', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', '2026-03-15 08:10:00', '2026-03-15 08:10:00', 'admin', SYSDATE(), '', NULL, '演示员工-研发'),
    (12, 104, 'emp_sunran', '孙冉', '00', 'sunran@test.local', '13900000012', '1', '/profile/avatar/2026/03/15/7894bc934f72455c99200605df1cd1e4.png', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', '2026-03-15 08:15:00', '2026-03-15 08:15:00', 'admin', SYSDATE(), '', NULL, '演示员工-市场'),
    (13, 106, 'emp_hemin', '何敏', '00', 'hemin@test.local', '13900000013', '1', '/profile/avatar/2026/03/15/2af222f65884486aa58bd4c98768c265.png', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', '2026-03-15 08:20:00', '2026-03-15 08:20:00', 'admin', SYSDATE(), '', NULL, '演示员工-财务'),
    (14, 107, 'emp_zhoukai', '周凯', '00', 'zhoukai@test.local', '13900000014', '0', '/profile/avatar/2026/03/15/7894bc934f72455c99200605df1cd1e4.png', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', '2026-03-15 08:25:00', '2026-03-15 08:25:00', 'admin', SYSDATE(), '', NULL, '演示员工-运维');

INSERT INTO sys_user_role (user_id, role_id)
VALUES
    (11, 3),
    (12, 3),
    (13, 3),
    (14, 3);

INSERT INTO sys_user_post (user_id, post_id)
VALUES
    (11, 2),
    (12, 4),
    (13, 3),
    (14, 4);

-- 员工档案
INSERT INTO emp_employee
(employee_id, user_id, employee_no, employee_name, gender, dept_id, post_id, phone_number, email, id_card, entry_date, regular_date, departure_date, status, base_salary, education, birthday, address, emergency_contact, emergency_phone, archive_files, intro, create_by, create_time, remark)
VALUES
    (102, 11, 'EMP003', '李威', '0', 103, 2, '13900000011', 'liwei@test.local', '430100199402150011', '2025-03-01', '2025-06-01', NULL, '1', 12500.00, '本科', '1994-02-15', '深圳市南山区科技园', '李建国', '13800010011', '/profile/upload/2026/03/15/data_1773483084619_20260315122703A001.xlsx', '研发骨干员工，用于员工门户与审批流程演示。', 'admin', SYSDATE(), '演示员工-研发'),
    (103, 12, 'EMP004', '孙冉', '1', 104, 4, '13900000012', 'sunran@test.local', '430100199608200022', '2025-08-18', '2025-11-18', NULL, '1', 9800.00, '本科', '1996-08-20', '深圳市福田区数字产业园', '孙海', '13800010012', '', '市场员工示例，用于普通预约和建议流程测试。', 'admin', SYSDATE(), '演示员工-市场'),
    (104, 13, 'EMP005', '何敏', '1', 106, 3, '13900000013', 'hemin@test.local', '430100199305120033', '2025-12-01', NULL, NULL, '0', 10800.00, '硕士', '1993-05-12', '长沙市梅溪湖国际新城', '何建华', '13800010013', '/profile/upload/2026/03/15/data_1773483084619_20260315122703A001.xlsx', '财务试用期员工，用于待审批与试用状态场景测试。', 'admin', SYSDATE(), '演示员工-财务'),
    (105, 14, 'EMP006', '周凯', '0', 107, 4, '13900000014', 'zhoukai@test.local', '430100199111050044', '2024-04-10', '2024-07-10', '2026-03-01', '2', 9200.00, '大专', '1991-11-05', '深圳市宝安区航城大道', '周建成', '13800010014', '', '离职员工示例，用于历史记录与离职场景测试。', 'admin', SYSDATE(), '演示员工-运维离职');

-- 考勤记录
INSERT INTO emp_attendance
(attendance_id, employee_id, attendance_date, check_in_time, check_out_time, status, late_minutes, early_leave_minutes, overtime_hours, work_hours, source, create_by, create_time, remark)
VALUES
    (1100, 102, '2026-03-10', '2026-03-10 08:56:00', '2026-03-10 18:22:00', '0', 0, 0, 0.50, 9.43, 'portal', 'emp_liwei', SYSDATE(), '冲刺支持'),
    (1101, 102, '2026-03-11', '2026-03-11 09:08:00', '2026-03-11 18:35:00', '1', 8, 0, 0.58, 9.45, 'portal', 'emp_liwei', SYSDATE(), '晨会后迟到'),
    (1102, 102, '2026-03-12', '2026-03-12 08:49:00', '2026-03-12 19:05:00', '0', 0, 0, 1.08, 10.27, 'portal', 'emp_liwei', SYSDATE(), '版本发布日'),
    (1103, 102, '2026-03-13', '2026-03-13 08:58:00', '2026-03-13 17:48:00', '2', 0, 12, 0.00, 8.83, 'portal', 'emp_liwei', SYSDATE(), '提前离岗'),
    (1104, 103, '2026-03-10', '2026-03-10 08:59:00', '2026-03-10 18:06:00', '0', 0, 0, 0.10, 9.12, 'portal', 'emp_sunran', SYSDATE(), '正常出勤'),
    (1105, 103, '2026-03-11', '2026-03-11 09:16:00', '2026-03-11 18:18:00', '1', 16, 0, 0.13, 9.03, 'portal', 'emp_sunran', SYSDATE(), '地铁晚点'),
    (1106, 103, '2026-03-12', '2026-03-12 08:57:00', '2026-03-12 18:41:00', '0', 0, 0, 0.68, 9.73, 'portal', 'emp_sunran', SYSDATE(), '活动复盘'),
    (1107, 103, '2026-03-13', '2026-03-13 08:54:00', '2026-03-13 18:12:00', '0', 0, 0, 0.20, 9.30, 'portal', 'emp_sunran', SYSDATE(), '正常出勤'),
    (1108, 104, '2026-03-10', '2026-03-10 08:52:00', '2026-03-10 18:05:00', '0', 0, 0, 0.08, 9.22, 'portal', 'emp_hemin', SYSDATE(), '试用期考勤'),
    (1109, 104, '2026-03-11', NULL, NULL, '4', 0, 0, 0.00, 0.00, 'system', 'admin', SYSDATE(), '请假一天'),
    (1110, 104, '2026-03-12', '2026-03-12 09:03:00', '2026-03-12 18:09:00', '0', 0, 0, 0.10, 9.10, 'portal', 'emp_hemin', SYSDATE(), '返岗上班'),
    (1111, 104, '2026-03-13', '2026-03-13 08:51:00', '2026-03-13 18:28:00', '0', 0, 0, 0.47, 9.62, 'portal', 'emp_hemin', SYSDATE(), '财务月结'),
    (1112, 105, '2026-02-25', '2026-02-25 08:47:00', '2026-02-25 18:10:00', '0', 0, 0, 0.17, 9.38, 'system', 'admin', SYSDATE(), '离职前出勤'),
    (1113, 105, '2026-02-26', '2026-02-26 09:02:00', '2026-02-26 18:02:00', '0', 0, 0, 0.00, 9.00, 'system', 'admin', SYSDATE(), '离职前出勤');

-- 请假记录
INSERT INTO emp_leave
(leave_id, employee_id, leave_type, start_time, end_time, leave_days, reason, status, approver_id, approver_name, approve_time, approve_remark, create_by, create_time, remark)
VALUES
    (1100, 102, '3', '2026-03-18 09:00:00', '2026-03-18 18:00:00', 1.00, '证件续期办理', '0', NULL, '', NULL, '', 'emp_liwei', SYSDATE(), '待审批年假'),
    (1101, 102, '1', '2026-03-05 09:00:00', '2026-03-05 18:00:00', 1.00, '处理家庭事务', '1', 1, 'admin', '2026-03-04 16:00:00', '同意请假', 'emp_liwei', SYSDATE(), '已通过事假'),
    (1102, 103, '2', '2026-03-07 09:00:00', '2026-03-07 18:00:00', 1.00, '发热就诊', '1', 1, 'admin', '2026-03-06 18:10:00', '注意休息', 'emp_sunran', SYSDATE(), '已通过病假'),
    (1103, 103, '1', '2026-03-20 13:00:00', '2026-03-20 18:00:00', 0.50, '续签租房合同', '0', NULL, '', NULL, '', 'emp_sunran', SYSDATE(), '待审批半天请假'),
    (1104, 104, '2', '2026-03-11 09:00:00', '2026-03-11 18:00:00', 1.00, '复查体检', '1', 1, 'admin', '2026-03-10 20:00:00', '同意请假', 'emp_hemin', SYSDATE(), '病假示例'),
    (1105, 105, '3', '2026-02-28 09:00:00', '2026-02-28 18:00:00', 1.00, '离职交接处理', '2', 1, 'admin', '2026-02-27 17:00:00', '交接期需在岗', 'emp_zhoukai', SYSDATE(), '被驳回年假');

-- 薪资记录
INSERT INTO emp_salary
(salary_id, employee_id, salary_month, base_salary, attendance_days, leave_days, overtime_hours, attendance_bonus, leave_deduction, overtime_pay, should_salary, actual_salary, status, issue_date, create_by, create_time, remark)
VALUES
    (1100, 102, '2026-02', 12500.00, 20, 1.00, 6.50, 300.00, 430.00, 520.00, 12890.00, 12890.00, '1', '2026-03-05 10:00:00', 'admin', SYSDATE(), '研发二月工资'),
    (1101, 102, '2026-03', 12500.00, 13, 1.00, 2.16, 180.00, 430.00, 173.00, 12423.00, 12423.00, '0', NULL, 'admin', SYSDATE(), '研发三月待发工资'),
    (1102, 103, '2026-02', 9800.00, 21, 1.00, 2.20, 260.00, 338.00, 165.00, 9887.00, 9887.00, '1', '2026-03-05 10:10:00', 'admin', SYSDATE(), '市场二月工资'),
    (1103, 103, '2026-03', 9800.00, 14, 0.50, 1.11, 150.00, 169.00, 83.00, 9864.00, 9864.00, '0', NULL, 'admin', SYSDATE(), '市场三月待发工资'),
    (1104, 104, '2026-02', 10800.00, 20, 0.00, 1.80, 220.00, 0.00, 145.00, 11165.00, 11165.00, '1', '2026-03-05 10:20:00', 'admin', SYSDATE(), '财务二月工资'),
    (1105, 104, '2026-03', 10800.00, 12, 1.00, 0.65, 100.00, 372.00, 52.00, 10580.00, 10580.00, '0', NULL, 'admin', SYSDATE(), '财务三月待发工资'),
    (1106, 105, '2026-02', 9200.00, 18, 0.00, 0.17, 120.00, 0.00, 13.00, 9333.00, 9333.00, '1', '2026-03-02 15:00:00', 'admin', SYSDATE(), '运维离职结算工资');

-- 建议记录
INSERT INTO emp_suggestion
(suggestion_id, employee_id, suggestion_type, title, content, images, status, reply_content, reply_by, reply_time, create_by, create_time, remark)
VALUES
    (1100, 102, '1', '增加考勤异常原因字段', '建议在迟到和早退记录中增加原因说明字段，方便主管审核。', '', '1', '已纳入下一轮迭代计划。', 'admin', '2026-03-12 11:00:00', 'emp_liwei', SYSDATE(), '流程优化建议'),
    (1101, 102, '3', '首页增加项目看板快捷入口', '研发员工希望在门户首页直达本周项目看板，提高查看效率。', '', '0', '', '', NULL, 'emp_liwei', SYSDATE(), '系统功能建议'),
    (1102, 103, '2', '每周补充水果和咖啡', '建议每周三固定提供水果和咖啡，提升团队福利体验。', '', '2', '本季度预算暂时无法覆盖。', 'admin', '2026-03-10 16:30:00', 'emp_sunran', SYSDATE(), '福利建议'),
    (1103, 103, '4', '会议状态增加颜色区分', '建议对待审批、已通过、已完成的会议状态使用不同颜色显示。', '', '1', '前端调整已排期处理。', 'admin', '2026-03-13 09:20:00', 'emp_sunran', SYSDATE(), '界面优化建议'),
    (1104, 104, '1', '报销附件支持拖拽上传', '财务经常需要一次上传多份附件，建议支持拖拽上传。', '', '0', '', '', NULL, 'emp_hemin', SYSDATE(), '财务流程建议'),
    (1105, 105, '4', '统一离职交接清单模板', '建议由人事维护统一的离职交接清单模板，避免交接遗漏。', '', '1', '该事项已转交人事团队处理。', 'admin', '2026-02-28 15:00:00', 'emp_zhoukai', SYSDATE(), '离职流程建议');

-- 会议记录
INSERT INTO emp_meeting
(meeting_id, employee_id, subject, meeting_date, start_time, end_time, meeting_room, attendee_names, meeting_link, content, status, approve_remark, approved_by, approved_time, create_by, create_time, remark)
VALUES
    (1100, 102, '研发迭代评审会', '2026-03-17', '10:00', '11:30', 'A-301会议室', '李威、admin、若依', 'https://meeting.example.com/dev-review', '评审版本3.4剩余任务与测试排期。', '1', '已通过审批', 'admin', '2026-03-15 09:00:00', 'emp_liwei', SYSDATE(), '研发会议'),
    (1101, 102, '跨部门需求同步会', '2026-03-19', '15:00', '16:00', '线上会议室A', '李威、孙冉', 'https://meeting.example.com/clarify', '同步活动页面字段和跟踪需求。', '0', '', '', NULL, 'emp_liwei', SYSDATE(), '待审批会议'),
    (1102, 103, '市场活动复盘会', '2026-03-18', '14:00', '15:00', 'B-201会议室', '孙冉、admin', 'https://meeting.example.com/campaign', '复盘三月上半月活动转化数据。', '1', '会议室已预留', 'admin', '2026-03-15 09:30:00', 'emp_sunran', SYSDATE(), '市场会议'),
    (1103, 103, '品牌周例会', '2026-03-21', '10:30', '11:00', '线上会议室B', '孙冉', 'https://meeting.example.com/brand-weekly', '同步下周内容发布节奏。', '0', '', '', NULL, 'emp_sunran', SYSDATE(), '待审批周会'),
    (1104, 104, '财务月中核对会', '2026-03-16', '09:30', '10:30', 'C-102会议室', '何敏、admin', 'https://meeting.example.com/finance-check', '核对三月上旬差旅与采购报销单据。', '1', '请准时参加', 'admin', '2026-03-15 10:00:00', 'emp_hemin', SYSDATE(), '财务会议'),
    (1105, 104, '档案规范培训会', '2026-03-22', '16:00', '17:00', '线上会议室C', '何敏、李威、孙冉', 'https://meeting.example.com/fee-train', '培训档案命名规则和附件提交流程。', '0', '', '', NULL, 'emp_hemin', SYSDATE(), '培训会议'),
    (1106, 105, '运维交接收尾会', '2026-02-27', '15:00', '16:00', '机房值守区', '周凯、admin', 'https://meeting.example.com/ops-handover', '确认最终系统交接和账号回收任务。', '3', '交接已完成', 'admin', '2026-02-27 17:30:00', 'emp_zhoukai', SYSDATE(), '已完成会议'),
    (1107, 105, '备机房巡检会', '2026-02-28', '11:00', '11:30', 'D-101会议室', '周凯', 'https://meeting.example.com/ops-room', '原定巡检安排因离职交接取消。', '4', '因交接计划取消', 'admin', '2026-02-28 09:00:00', 'emp_zhoukai', SYSDATE(), '已取消会议');

COMMIT;

CREATE TABLE IF NOT EXISTS emp_meeting_room (
                                                room_id        BIGINT          NOT NULL AUTO_INCREMENT COMMENT '会议室ID',
                                                room_name      VARCHAR(100)    NOT NULL COMMENT '会议室名称',
                                                room_location  VARCHAR(200)    DEFAULT '' COMMENT '会议室位置',
                                                capacity       INT             DEFAULT 0 COMMENT '容纳人数',
                                                room_type      VARCHAR(30)     DEFAULT 'offline' COMMENT '会议室类型',
                                                status         CHAR(1)         DEFAULT '0' COMMENT '状态（0启用 1停用）',
                                                sort_order     INT             DEFAULT 0 COMMENT '显示排序',
                                                create_by      VARCHAR(64)     DEFAULT 'admin' COMMENT '创建者',
                                                create_time    DATETIME        DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                update_by      VARCHAR(64)     DEFAULT '' COMMENT '更新者',
                                                update_time    DATETIME        DEFAULT NULL COMMENT '更新时间',
                                                remark         VARCHAR(500)    DEFAULT NULL COMMENT '备注',
                                                PRIMARY KEY (room_id),
                                                UNIQUE KEY uk_emp_meeting_room_name (room_name)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='会议室主数据表';

INSERT INTO emp_meeting_room (room_name, room_location, capacity, room_type, status, sort_order, create_by, remark)
VALUES
    ('A-301会议室', 'A座 3层 301', 12, 'offline', '0', 10, 'admin', '小型评审会议室'),
    ('A-502会议室', 'A座 5层 502', 20, 'offline', '0', 20, 'admin', '部门例会会议室'),
    ('B-201培训室', 'B座 2层 201', 36, 'training', '0', 30, 'admin', '培训与宣讲'),
    ('C-董事会议室', 'C座 8层', 16, 'offline', '0', 40, 'admin', '高层会议'),
    ('腾讯会议 1 号室', '线上会议', 100, 'online', '0', 50, 'admin', '远程协作'),
    ('腾讯会议 2 号室', '线上会议', 100, 'online', '0', 60, 'admin', '远程面试'),
    ('飞书会议 Alpha', '线上会议', 80, 'online', '0', 70, 'admin', '跨部门协作')
ON DUPLICATE KEY UPDATE
                     room_location = VALUES(room_location),
                     capacity = VALUES(capacity),
                     room_type = VALUES(room_type),
                     status = VALUES(status),
                     sort_order = VALUES(sort_order),
                     update_by = 'admin',
                     update_time = NOW(),
                     remark = VALUES(remark);

INSERT INTO emp_meeting_room (room_name, room_location, capacity, room_type, status, sort_order, create_by, remark)
SELECT DISTINCT
    m.meeting_room,
    '历史会议数据导入',
    0,
    'legacy',
    '0',
    900,
    'admin',
    '由既有会议记录自动补齐'
FROM emp_meeting m
WHERE m.meeting_room IS NOT NULL
  AND TRIM(m.meeting_room) <> ''
ON DUPLICATE KEY UPDATE
                     update_by = 'admin',
                     update_time = NOW();

SET @db_name = DATABASE();

SET @drop_images_sql = (
    SELECT IF(
                   EXISTS (
                       SELECT 1
                       FROM information_schema.columns
                       WHERE table_schema = @db_name
                         AND table_name = 'emp_suggestion'
                         AND column_name = 'images'
                   ),
                   'ALTER TABLE emp_suggestion DROP COLUMN images',
                   'SELECT ''emp_suggestion.images already removed'' AS message'
           )
);

PREPARE stmt FROM @drop_images_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
