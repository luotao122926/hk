package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.api.convert.SysSystemConvert;
import com.hk.system.api.domain.dto.SysSystemDTO;
import com.hk.system.domain.SysBtn;
import com.hk.system.domain.SysMenu;
import com.hk.system.domain.SysPage;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.domain.SysSystemMenu;
import com.hk.system.domain.vo.SysSystemResourceTree;
import com.hk.system.domain.vo.SysSystemResourceTreeNode;
import com.hk.system.mapper.*;
import com.hk.system.service.ISysSystemService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 系统模块管理服务实现。
 */
@Service
public class SysSystemServiceImpl extends ServiceImpl<SysSystemMapper, SysSystem> implements ISysSystemService {
    @Resource
    private SysSystemMapper systemMapper;

    @Resource
    private SysSystemMenuMapper systemMenuMapper;

    @Resource
    private SysMenuMapper menuMapper;

    @Resource
    private SysPageMapper pageMapper;

    @Resource
    private SysBtnMapper btnMapper;

    @Resource
    private SysMenuPageMapper menuPageMapper;

    @Resource
    private SysSystemConvert systemConvert;

    @Override
    public List<SysSystem> selectSystemList(SysSystem system) {
        return systemMapper.selectSystemList(system);
    }

    @Override
    public List<SysSystem> selectSystemAll() {
        return systemMapper.selectSystemAll();
    }

    @Override
    public List<SysSystem> selectSystemListByUserId(Long userId) {
        if (SecurityUtils.isAdmin(userId)) {
            return systemMapper.selectSystemAll();
        }
        return systemMapper.selectSystemListByUserId(userId);
    }

    @Override
    public List<Long> selectSystemListByRoleId(Long roleId) {
        return systemMapper.selectSystemListByRoleId(roleId);
    }

    @Override
    public List<Long> selectMenuListBySystemId(Long systemId) {
        return systemMenuMapper.selectMenuListBySystemId(systemId);
    }

    @Override
    public SysSystemResourceTree selectSystemResourceTree(Long systemId) {
        List<SysMenu> menus = menuMapper.selectMenuList(new SysMenu());
        List<SysPage> pages = pageMapper.selectPageAll();
        List<SysBtn> buttons = btnMapper.selectBtnAll();
        List<Long> checkedMenuIds = systemId == null || systemId <= 0
                ? List.of()
                : systemMenuMapper.selectMenuListBySystemId(systemId);

        Map<String, SysSystemResourceTreeNode> nodeMap = new LinkedHashMap<>();
        Map<String, List<SysSystemResourceTreeNode>> childrenByParent = new HashMap<>();

        for (SysMenu menu : menus) {
            SysSystemResourceTreeNode node = new SysSystemResourceTreeNode(
                    menuKey(menu.getMenuId()), menu.getMenuName(), "M", false);
            nodeMap.put(node.getId(), node);
            childrenByParent.computeIfAbsent(menuKey(menu.getParentId()), key -> new ArrayList<>()).add(node);
        }
        Map<Long, SysPage> pageById = pages.stream().collect(java.util.stream.Collectors.toMap(
                SysPage::getPageId, page -> page, (left, right) -> left));
        List<SysMenuPage> menuPages = menuPageMapper.selectMenuPageList(new SysMenuPage()).stream()
                .filter(relation -> Objects.equals(systemId, relation.getSystemId()))
                .toList();
        for (SysMenuPage relation : menuPages) {
            SysPage page = pageById.get(relation.getPageId());
            if (page == null) {
                continue;
            }
            SysSystemResourceTreeNode node = new SysSystemResourceTreeNode(
                    pageKey(page.getPageId()), page.getPageName(), "C", true);
            nodeMap.put(node.getId(), node);
            String parentKey = page.getParentId() == null || page.getParentId() == 0
                    ? menuKey(relation.getMenuId())
                    : pageKey(page.getParentId());
            childrenByParent.computeIfAbsent(parentKey, key -> new ArrayList<>()).add(node);
        }
        for (SysBtn button : buttons) {
            SysSystemResourceTreeNode node = new SysSystemResourceTreeNode(
                    btnKey(button.getBtnId()), button.getBtnName(), "F", true);
            childrenByParent.computeIfAbsent(pageKey(button.getPageId()), key -> new ArrayList<>()).add(node);
        }
        for (Map.Entry<String, List<SysSystemResourceTreeNode>> entry : childrenByParent.entrySet()) {
            SysSystemResourceTreeNode parent = nodeMap.get(entry.getKey());
            if (parent != null) {
                parent.getChildren().addAll(entry.getValue());
            }
        }

        List<SysSystemResourceTreeNode> roots = childrenByParent.getOrDefault(menuKey(0L), List.of());
        List<String> checkedKeys = new ArrayList<>();
        for (Long menuId : checkedMenuIds) {
            SysSystemResourceTreeNode node = nodeMap.get(menuKey(menuId));
            if (node != null) {
                collectCheckedKeys(node, checkedKeys);
            }
        }
        return new SysSystemResourceTree(roots, checkedKeys);
    }

    @Override
    public SysSystem selectSystemById(Long systemId) {
        return systemMapper.selectSystemById(systemId);
    }

    @Override
    public SysSystemDTO selectSystemDetailById(Long systemId) {
        SysSystemDTO system = systemConvert.toDto(systemMapper.selectSystemById(systemId));
        if (StringUtils.isNotNull(system)) {
            List<Long> menuIds = systemMenuMapper.selectMenuListBySystemId(systemId);
            system.setMenuIds(menuIds.toArray(new Long[0]));
        }
        return system;
    }

    @Override
    public boolean checkSystemNameUnique(SysSystem system) {
        Long systemId = StringUtils.isNull(system.getSystemId()) ? -1L : system.getSystemId();
        SysSystem info = systemMapper.checkSystemNameUnique(system.getSystemName());
        return StringUtils.isNull(info) || info.getSystemId().longValue() == systemId.longValue()
                ? UserConstants.UNIQUE
                : UserConstants.NOT_UNIQUE;
    }

    @Override
    public boolean checkSystemCodeUnique(SysSystem system) {
        Long systemId = StringUtils.isNull(system.getSystemId()) ? -1L : system.getSystemId();
        SysSystem info = systemMapper.checkSystemCodeUnique(system.getSystemCode());
        return StringUtils.isNull(info) || info.getSystemId().longValue() == systemId.longValue()
                ? UserConstants.UNIQUE
                : UserConstants.NOT_UNIQUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSystem(SysSystemDTO system) {
        SysSystem entity = systemConvert.toEntity(system);
        int rows = systemMapper.insertSystem(entity);
        system.setSystemId(entity.getSystemId());
        insertSystemMenu(system);
        return rows;
    }

    @Override
    public int batchInsert(List<SysSystem> list) {
        return list == null || list.isEmpty() ? 0 : systemMapper.batchInsert(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSystem(SysSystemDTO system) {
        int rows = systemMapper.updateSystem(systemConvert.toEntity(system));
        systemMenuMapper.deleteSystemMenuBySystemId(system.getSystemId());
        insertSystemMenu(system);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSystemByIds(Long[] systemIds) {
        for (Long systemId : systemIds) {
            SysSystem system = systemMapper.selectSystemById(systemId);
            if (StringUtils.isNull(system)) {
                continue;
            }
            if (systemMapper.countRoleSystemBySystemId(systemId) > 0) {
                throw new ServiceException(String.format("系统%s已分配角色，不能删除", system.getSystemName()));
            }
        }
        systemMenuMapper.deleteSystemMenuBySystemIds(systemIds);
        return systemMapper.deleteSystemByIds(systemIds);
    }

    private int insertSystemMenu(SysSystemDTO system) {
        if (system.getMenuIds() == null || system.getMenuIds().length == 0) {
            return 0;
        }
        List<Long> menuIds = Arrays.stream(system.getMenuIds())
                .filter(StringUtils::isNotNull)
                .distinct()
                .toList();
        if (menuIds.isEmpty()) {
            return 0;
        }
        List<Long> validMenuIds = systemMenuMapper.selectPageIdsByMenuIds(menuIds);
        if (validMenuIds.size() != menuIds.size()) {
            throw new ServiceException("系统只能关联有效的菜单目录");
        }
        List<SysSystemMenu> list = new ArrayList<>();
        for (Long menuId : validMenuIds) {
            SysSystemMenu systemMenu = new SysSystemMenu();
            systemMenu.setSystemId(system.getSystemId());
            systemMenu.setMenuId(menuId);
            list.add(systemMenu);
        }
        return systemMenuMapper.batchSystemMenu(list);
    }

    private String menuKey(Long id) {
        return "menu:" + (id == null ? 0L : id);
    }

    private String pageKey(Long id) {
        return "page:" + (id == null ? 0L : id);
    }

    private String btnKey(Long id) {
        return "btn:" + (id == null ? 0L : id);
    }

    private void collectCheckedKeys(SysSystemResourceTreeNode node, List<String> checkedKeys) {
        checkedKeys.add(node.getId());
        for (SysSystemResourceTreeNode child : node.getChildren()) {
            collectCheckedKeys(child, checkedKeys);
        }
    }
}
