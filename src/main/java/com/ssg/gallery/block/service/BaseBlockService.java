package com.ssg.gallery.block.service;

import com.ssg.gallery.block.entity.Block;
import com.ssg.gallery.block.repository.BlockRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BaseBlockService implements BlockService {

    private final BlockRepository blockRepository;

    // 토큰 차단 데이터 삽입
    @Override
    public void add(String token) {
        String hash = DigestUtils.sha256Hex(token);
        if (!blockRepository.existsByTokenHash(hash)) {
            blockRepository.save(new Block(hash));
        }
    }

    // 토큰 차단 데이터가 있는지 확인
    @Override
    public boolean has(String token) {
        String hash = DigestUtils.sha256Hex(token);
        return blockRepository.existsByTokenHash(hash);
    }
}
