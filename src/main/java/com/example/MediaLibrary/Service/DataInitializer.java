package com.example.MediaLibrary.Service;

import com.example.MediaLibrary.Entity.Model.MediaLib;
import com.example.MediaLibrary.Entity.Model.MediaType;
import com.example.MediaLibrary.Entity.Model.Users;
import com.example.MediaLibrary.Service.MediaService.MediaLibService;
import com.example.MediaLibrary.repository.MediaLibRepository;
import com.example.MediaLibrary.repository.UsersRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;

@Component
public class DataInitializer {
    private final MediaLibRepository mediaLibRepository;
    private final UsersRepository usersRepository;

    @Value("${upload.dir}")
    private String uploadDir;

    public DataInitializer(MediaLibRepository mediaLibRepository, UsersRepository usersRepository){
        this.mediaLibRepository = mediaLibRepository;
        this.usersRepository = usersRepository;
    }

    @PostConstruct
    public void init(){
        if(usersRepository.count() == 0){
            Users users = new Users();
            users.setUsername("admin");
            users.setEmail("admin@admin.ru");
            String encPassword = new BCryptPasswordEncoder().encode("12");
            users.setPassword(encPassword);
            users.setDate_of_birth("03/11/2005");
            usersRepository.save(users);

            List<MediaLib> mediaList = List.of(
                    createMedia(MediaType.Movie, "Фильм 1", "2018-01-01", "Боевик", "movie1.MP4", users),
                    createMedia(MediaType.Movie, "Фильм 2", "2018-02-01", "Комедия", "movie2.MP4", users),
                    createMedia(MediaType.Music, "Smells Like Teen Spirit", "2025-05-23", "Nirvana", "Нирвана - Smells Like Teen Spirit.mp3", users),
                    createMedia(MediaType.Music, "Искала", "2025-05-23", "Земфира", "zemfira-iskala.mp3", users),
                    createMedia(MediaType.Music, "Кукла Колдуна", "2025-05-23", "Король и Шут", "korol-i-shut-kukla-kolduna.mp3", users),
                    createMedia(MediaType.Music, "The Show Mast Go On", "2025-05-23", "Queen", "bohemian_rhapsody_22. Queen - The Show Must Go On.mp3", users),
                    createMedia(MediaType.Music, "Butterfly", "2025-05-23", "Crazy Town", "246935384_456239705_crazy-town_butterfly_.mp3", users),
                    createMedia(MediaType.Music, "SAD!", "2025-05-23", "XXXTENTACION", "xxxtentacion_-_sad.mp3", users),

                    createMedia(MediaType.Book, "Цветы для Элджернона", "1966", "Дэниель Киз", "цветы_для_элджернона.pdf", users),
                    createMedia(MediaType.Book, "Великий Гэтсби", "1990", "Фицджеральд Фрэнсис", "Фицджеральд Фрэнсис. Великий Гэтсби - royallib.ru.txt", users),
                    createMedia(MediaType.Book, "1984", "1989", "Джордж Оруэлл", "Оруэлл Джордж. 1984 - royallib.ru.txt", users),
                    createMedia(MediaType.Book, "Заводной Апельсин", "1962", "Энтони Берджес", "Берджес Энтони. Заводной апельсин - royallib.com.txt", users),
                    createMedia(MediaType.Book, "Лолита", "1955", "Владимир Набоков", "лолита.txt", users),
                    createMedia(MediaType.Book, "Гордость и предубеждение", "2005", "Джейн Остин", "Остин (Остен) Джейн. Гордость и предубеждение - royallib.ru.txt", users),

                    createMedia(MediaType.Movie, "Эпизод 28. Депресняк", "2001", "Масяня", "Масяня. Эпизод 28. Депресняк.mp4", users),
                    createMedia(MediaType.Movie, "Эпизод 13. День радио", "2001", "Масяня", "Масяня  Эпизод 13  День радио.mp4", users),
                    createMedia(MediaType.Movie, "Эпизод 122. Сублимация", "2004", "Масяня", "Масяня. Эпизод 122. Сублимация.mp4", users),
                    createMedia(MediaType.Movie, "Эпизод 108. Ядрёный взрыв", "2003", "Масяня", "Масяня  Эпизод 108  Ядрёный взрыв.mp4", users),
                    createMedia(MediaType.Movie, "Эпизод 109. Нехилый супец", "2003", "Масяня", "нехилый_супец_109.mp4", users)

            );
            mediaLibRepository.saveAll(mediaList);
        }
    }

    private MediaLib createMedia(MediaType type, String name, String date, String description, String filename, Users users){
        MediaLib mediaLib = new MediaLib();
        mediaLib.setType(type);
        mediaLib.setName(name);
        mediaLib.setDate(date);
        mediaLib.setDescription(description);
        mediaLib.setFilename(filename);
        mediaLib.setUser(users);
        return mediaLib;
    }
}
