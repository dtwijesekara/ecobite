package com.ecobite.partnerservice.service;

import com.ecobite.partnerservice.dto.PartnerRequestDTO;
import com.ecobite.partnerservice.dto.PartnerResponseDTO;
import com.ecobite.partnerservice.entity.PartnerType;
import java.util.List;

public interface PartnerService {
    PartnerResponseDTO createPartner(PartnerRequestDTO dto, PartnerType type);
    List<PartnerResponseDTO> getAllPartners();
    PartnerResponseDTO getPartnerById(Long id);
    PartnerResponseDTO updatePartner(Long id, PartnerRequestDTO dto);
    void deletePartner(Long id);
}