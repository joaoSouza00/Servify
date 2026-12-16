package com.servify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.servify.TestAccounts.Account;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

/** Cria publicações pela própria API para os testes de integração. */
public final class TestPosts {

    public static final int PINTOR = 3;
    public static final int ELETRICISTA = 1;

    private TestPosts() {
    }

    /** Publicação na categoria Pintor; sem imagens informadas, envia uma PNG. Devolve o id. */
    public static String create(MockMvc mockMvc, Account account, MockMultipartFile... images) throws Exception {
        return create(mockMvc, account, PINTOR, images);
    }

    public static String create(MockMvc mockMvc, Account account, int categoryId, MockMultipartFile... images)
            throws Exception {
        MockMultipartHttpServletRequestBuilder request = multipart("/api/posts");
        if (images.length == 0) {
            request.file(TestImages.file("images", "capa.png", TestImages.png()));
        }
        for (MockMultipartFile image : images) {
            request.file(image);
        }
        request.param("description", "Pintura de fachada com textura.");
        request.param("categoryId", String.valueOf(categoryId));
        request.header("Authorization", account.bearer());
        String body = mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }
}
