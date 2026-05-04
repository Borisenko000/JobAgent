package job.agent.service;

import job.agent.db.entity.Setting;
import job.agent.db.repository.SettingRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Domain layer: хранение пар ключ-значение в БД.
 * Единственный слой, который знает про SettingRepository и Setting entity.
 */
@Service
public class SettingService {

    private final SettingRepository settingRepository;

    public SettingService(SettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    public Optional<String> get(String key) {
        return settingRepository.findById(key).map(Setting::getValue);
    }

    public void set(String key, String value) {
        Setting setting = settingRepository.findById(key).orElse(new Setting());
        setting.setKey(key);
        setting.setValue(value);
        settingRepository.save(setting);
    }
}
