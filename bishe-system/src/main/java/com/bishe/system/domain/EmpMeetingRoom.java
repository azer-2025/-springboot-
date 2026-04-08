package com.bishe.system.domain;

import com.bishe.common.core.domain.BaseEntity;

public class EmpMeetingRoom extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long roomId;

    private String roomName;

    private String roomLocation;

    private Integer capacity;

    private String roomType;

    private String status;

    private Integer sortOrder;

    public Long getRoomId()
    {
        return roomId;
    }

    public void setRoomId(Long roomId)
    {
        this.roomId = roomId;
    }

    public String getRoomName()
    {
        return roomName;
    }

    public void setRoomName(String roomName)
    {
        this.roomName = roomName;
    }

    public String getRoomLocation()
    {
        return roomLocation;
    }

    public void setRoomLocation(String roomLocation)
    {
        this.roomLocation = roomLocation;
    }

    public Integer getCapacity()
    {
        return capacity;
    }

    public void setCapacity(Integer capacity)
    {
        this.capacity = capacity;
    }

    public String getRoomType()
    {
        return roomType;
    }

    public void setRoomType(String roomType)
    {
        this.roomType = roomType;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Integer getSortOrder()
    {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder)
    {
        this.sortOrder = sortOrder;
    }
}
