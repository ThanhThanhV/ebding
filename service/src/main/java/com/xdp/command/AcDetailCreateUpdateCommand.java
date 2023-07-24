package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class AcDetailCreateUpdateCommand implements Serializable {
    private String categoryCode;
    //    STT
    private String number;

    //  danh dau cac noi dung kiem tra co quan he thu bac, cha con
    private String parentNumber;

//    //    khoi noi dung vd tong hop ket qua tham dinh
//    private String blockContent;

    //    Nội dung kiểm tra
    private String requireContent;

    //    Thời gian thực tế để thực hiện
    private String actualProcessTime;

    //    phuong tien dang tai
    private String mediaMethod;

//    so bao/ngay dang tai
    private String mediaRefNo;
    private String note;

    private Boolean result;
}
