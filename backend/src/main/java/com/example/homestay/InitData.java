package com.example.homestay;

import com.example.homestay.mapper.HotelMapper;
import com.example.homestay.entity.Hotel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class InitData implements CommandLineRunner {

    @Autowired
    private HotelMapper hotelMapper;

    @Override
    public void run(String... args) throws Exception {
        // 更新民宿1的图片
        Hotel hotel = hotelMapper.selectById(1L);
        if (hotel != null && (hotel.getImages() == null || hotel.getImages().equals("[]"))) {
            hotel.setImages("[\"http://localhost:8081/uploads/1.jpg\"]");
            hotelMapper.updateById(hotel);
            System.out.println("已更新民宿1的图片");
        }
    }
}
