package com.example.saferoute.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.saferoute.models.Hazard;
import com.example.saferoute.repositories.HazardRepository;

import java.util.List;

public class HazardViewModel extends AndroidViewModel {
    private HazardRepository repository;
    private MutableLiveData<List<Hazard>> hazards;

    public HazardViewModel(@NonNull Application application) {
        super(application);
        repository = new HazardRepository(application);
        hazards = new MutableLiveData<>();
    }

    public LiveData<List<Hazard>> getHazards() {
        if (hazards.getValue() == null) {
            loadHazards();
        }
        return hazards;
    }

    public void loadHazards() {
        hazards.setValue(repository.getAllHazards());
    }

    public void addHazard(Hazard hazard) {
        repository.addHazard(hazard);
        loadHazards();
    }
}
