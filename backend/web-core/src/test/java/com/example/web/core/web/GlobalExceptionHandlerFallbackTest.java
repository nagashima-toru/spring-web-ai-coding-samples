package com.example.web.core.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.validation.Path;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.MethodParameter;

/** API 定義で必須の項目（field・message）に null を入れないための代わりの値を確かめる。 */
class GlobalExceptionHandlerFallbackTest {

    @Test
    void 検証パスの末尾に名前がある_その名前を返す() {
        assertThat(GlobalExceptionHandler.lastNode(path("create.request.code", "request", "code")))
                .isEqualTo("code");
    }

    @Test
    void 検証パスの末尾に名前が無い_名前の付いた最後の項目名を返す() {
        assertThat(GlobalExceptionHandler.lastNode(path("create.request", "request", null)))
                .isEqualTo("request");
    }

    @Test
    void 検証パスに名前の付いた項目が無い_固定の項目名を返す() {
        assertThat(GlobalExceptionHandler.lastNode(path("", null, "")))
                .isEqualTo(GlobalExceptionHandler.UNNAMED_FIELD);
    }

    @Test
    void 引数名が取れる_引数名を返す() throws NoSuchMethodException {
        MethodParameter parameter = new MethodParameter(target(), 0);
        parameter.initParameterNameDiscovery(new DefaultParameterNameDiscoverer());

        assertThat(GlobalExceptionHandler.parameterName(parameter)).isEqualTo("pageNumber");
    }

    @Test
    void 引数名が取れない_arg番号を返す() {
        MethodParameter parameter = mock(MethodParameter.class);
        when(parameter.getParameterName()).thenReturn(null);
        when(parameter.getParameterIndex()).thenReturn(2);

        assertThat(GlobalExceptionHandler.parameterName(parameter)).isEqualTo("arg2");
    }

    @Test
    void メッセージがある_そのまま返す() {
        assertThat(GlobalExceptionHandler.messageOrDefault("必須です")).isEqualTo("必須です");
    }

    @Test
    void メッセージが無い_既定の文言を返す() {
        assertThat(GlobalExceptionHandler.messageOrDefault(null))
                .isEqualTo(GlobalExceptionHandler.DEFAULT_FIELD_MESSAGE);
    }

    private static Method target() throws NoSuchMethodException {
        return Target.class.getDeclaredMethod("find", int.class);
    }

    private static Path path(String text, String... names) {
        List<Path.Node> nodes = Arrays.stream(names).map(name -> {
            Path.Node node = mock(Path.Node.class);
            when(node.getName()).thenReturn(name);
            return node;
        }).toList();
        return new Path() {
            @Override
            public Iterator<Node> iterator() {
                return nodes.iterator();
            }

            @Override
            public String toString() {
                return text;
            }
        };
    }

    /** 引数名の取得を試すためのメソッドを持つクラス。 */
    static final class Target {

        private Target() {
        }

        void find(int pageNumber) {
            // 引数名の取得を試すだけで、呼び出さない
        }
    }
}
