package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.AreaVersion;
import repository.AreaVersionRepository;

import java.util.List;

@ApplicationScoped
public class AreaService {

    @Inject
    private AreaVersionRepository areaVersionRepository;

    @Transactional
    public List<AreaVersion> allVersions() {
        return areaVersionRepository.findAll();
    }
}
