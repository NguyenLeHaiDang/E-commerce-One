package com.horstore.service;

import com.horstore.entity.Horse;
import java.util.List;

public interface WishlistService {
    boolean toggleWishlist(String email, Long horseId);
    List<Horse> getHorsesInWishlist(Integer userId);
    boolean isHorseInWishlist(String email, Long horseId);
}