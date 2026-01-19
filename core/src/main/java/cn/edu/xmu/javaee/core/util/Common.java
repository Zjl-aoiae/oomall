//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.core.util;

import cn.edu.xmu.javaee.core.model.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通用工具类
 *
 * @author Ming Qiu
 **/
@Slf4j
public class Common {

    // 将127.0.0.1形式的IP地址转换成十进制整数，这里没有进行任何错误处理
    public static Long ipToLong(String strIp) {
        Long[] ip = new Long[4];
        // 先找到IP地址字符串中.的位置
        int position1 = strIp.indexOf(".");
        int position2 = strIp.indexOf(".", position1 + 1);
        int position3 = strIp.indexOf(".", position2 + 1);
        // 将每个.之间的字符串转换成整型
        ip[0] = Long.parseLong(strIp.substring(0, position1));
        ip[1] = Long.parseLong(strIp.substring(position1 + 1, position2));
        ip[2] = Long.parseLong(strIp.substring(position2 + 1, position3));
        ip[3] = Long.parseLong(strIp.substring(position3 + 1));
        return (ip[0] << 24) + (ip[1] << 16) + (ip[2] << 8) + ip[3];
    }

    // 将十进制整数形式转换成127.0.0.1形式的ip地址
    public static String longToIP(Long longIp) {
        StringBuffer sb = new StringBuffer("");
        // 直接右移24位
        sb.append(String.valueOf((longIp >>> 24)));
        sb.append(".");
        // 将高8位置0，然后右移16位
        sb.append(String.valueOf((longIp & 0x00FFFFFF) >>> 16));
        sb.append(".");
        // 将高16位置0，然后右移8位
        sb.append(String.valueOf((longIp & 0x0000FFFF) >>> 8));
        sb.append(".");
        // 将高24位置0
        sb.append(String.valueOf((longIp & 0x000000FF)));
        return sb.toString();
    }

    /**
     * 生成九位数序号
     * 要保证同一服务的不同实例生成出的序号是不同的
     * @param  platform 机器号 如果一个服务有多个实例，机器号需不同，目前从1至36
     * @return 序号
     */
    public static String genSeqNum(int platform) {
        int maxNum = 36;
        int i;

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMddHHmmssS");
        LocalDateTime localDateTime = LocalDateTime.now();
        String strDate = localDateTime.format(dtf);
        StringBuffer sb = new StringBuffer(strDate);

        int count = 0;
        char[] str = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K',
                'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W',
                'X', 'Y', 'Z', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};

        SecureRandom r = new SecureRandom();
        while (count < 2) {
            i = Math.abs(r.nextInt(maxNum));
            if (i >= 0 && i < str.length) {
                sb.append(str[i]);
                count++;
            }
        }
        if (platform > 36){
            platform = 36;
        } else if (platform < 1){
            platform = 1;
        }

        sb.append(str[platform-1]);
        return sb.toString();
    }

    /**
     * 将Page<K>转化为PageInfo<T>
     * @param pagePo
     * @return
     */
    public static <T, K> PageInfo<T> transferToPageInfo(Page<K> pagePo, CloneFactoryCopy<T, K> copyFunc) {
        PageInfo<T> ret;
        if (Objects.isNull(pagePo.getContent()) || pagePo.getContent().isEmpty()) {
            ret = PageInfo.<T>builder()
                    .empty(true)
                    .content(Collections.emptyList())
                    .totalPages(pagePo.getTotalPages())
                    .number(pagePo.getNumber()+1)
                    .size(pagePo.getSize())
                    .build();
        }else{
            List<T> data = pagePo.getContent().stream().map(po -> copyFunc.apply(po)).collect(Collectors.toUnmodifiableList());
            ret = PageInfo.<T>builder().empty(false).totalPages(pagePo.getTotalPages())
                    .number(pagePo.getNumber()+1).size(pagePo.getSize()).content(data).build();
        }
        return ret;
    }

    /**
     * 将PageInfo<K>转化为PageInfo<T>
     * @param pagePo
     * @return
     */
    public static <T, K> PageInfo<T> transferToPageInfoData(PageInfo<K> pagePo, CloneFactoryCopy<T, K> copyFunc) {
        PageInfo<T> ret;
        if (Objects.isNull(pagePo.getContent()) || pagePo.getContent().isEmpty()) {
            ret = PageInfo.<T>builder()
                    .empty(true)
                    .content(Collections.emptyList())
                    .totalPages(pagePo.getTotalPages())
                    .number(pagePo.getNumber())
                    .size(pagePo.getSize())
                    .build();
        }else {
            List<T> data = pagePo.getContent().stream().map(po -> copyFunc.apply(po)).collect(Collectors.toUnmodifiableList());
            ret = PageInfo.<T>builder().empty(false).totalPages(pagePo.getTotalPages())
                    .number(pagePo.getNumber()).size(pagePo.getSize()).content(data).build();
        }
        return ret;
    }

    public static <T, K> PageInfo<T> transferToPageInfoList(List<K> pagePo,Integer page, Integer pageSize, CloneFactoryCopy<T, K> copyFunc){
        PageInfo<T> ret;
        if (Objects.isNull(pagePo) || pagePo.isEmpty()){
            ret = PageInfo.<T>builder()
                    .empty(true)
                    .content(Collections.emptyList())
                    .number(page)
                    .size(pageSize)
                    .build();
        }else {
            List<T> data = pagePo.stream().map(po -> copyFunc.apply(po)).collect(Collectors.toUnmodifiableList());
            ret = PageInfo.<T>builder().empty(false).number(page).size(pageSize).content(data).build();
        }
        return ret;
    }
}
