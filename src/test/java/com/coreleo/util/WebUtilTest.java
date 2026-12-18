package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;


import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.junit.jupiter.api.Test;

class WebUtilTest {

    private interface Answer {
        Object apply(Object[] args) throws Throwable;
    }

    /** Records every call made to a servlet object and answers from the given functions by method name. */
    private static final class Stub {
        final List<String> calls = new ArrayList<>();
        final List<Object[]> arguments = new ArrayList<>();
        final Map<String, Answer> answers = new HashMap<>();

        Stub answer(final String method, final Object value) {
            this.answers.put(method, args -> value);
            return this;
        }

        Stub answerWith(final String method, final Answer function) {
            this.answers.put(method, function);
            return this;
        }

        @SuppressWarnings("unchecked")
        <T> T as(final Class<T> type) {
            final InvocationHandler handler = (proxy, method, args) -> {
                this.calls.add(method.getName());
                this.arguments.add(args);
                final var function = this.answers.get(method.getName());
                if (function != null) {
                    return function.apply(args);
                }
                if (method.getReturnType() == boolean.class) {
                    return false;
                }
                if (method.getReturnType() == int.class) {
                    return 0;
                }
                return null;
            };
            return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, handler);
        }
    }

    private static HttpServletRequest requestWithParameters(final Map<String, String[]> parameters) {
        return new Stub().answer("getParameterMap", parameters)
                .answerWith("getParameter", args -> parameters.get(args[0]) == null ? null : parameters.get(args[0])[0])
                .as(HttpServletRequest.class);
    }

    @Test
    void detectsMobileClients() {
        assertTrue(WebUtil.isMobileClient(new Stub().answer("getHeader", "Mozilla/5.0 (iPhone) Mobile Safari")
                .as(HttpServletRequest.class)));
        assertFalse(WebUtil.isMobileClient(new Stub().answer("getHeader", "Mozilla/5.0 (Windows NT)")
                .as(HttpServletRequest.class)));
        assertFalse(WebUtil.isMobileClient(new Stub().as(HttpServletRequest.class)));
    }

    @Test
    void findsCookies() {
        final Cookie a = new Cookie("a", "1");
        final Cookie b = new Cookie("b", "2");
        final var request = new Stub().answer("getCookies", new Cookie[] { a, b }).as(HttpServletRequest.class);
        assertSame(b, WebUtil.getCookie(request, "b"));
        assertNull(WebUtil.getCookie(request, "c"));
        assertNull(WebUtil.getCookie(new Stub().as(HttpServletRequest.class), "a"));
    }

    @Test
    void setsCookies() {
        final var stub = new Stub();
        final var response = stub.as(HttpServletResponse.class);
        WebUtil.setCookie(response, "a", "1", 60);
        WebUtil.setCookie(response, "b", "2");
        final Cookie first = (Cookie) stub.arguments.get(0)[0];
        final Cookie second = (Cookie) stub.arguments.get(1)[0];
        assertEquals("a", first.getName());
        assertEquals("1", first.getValue());
        assertEquals(60, first.getMaxAge());
        assertEquals("b", second.getName());
        assertEquals(365 * 24 * 60 * 60, second.getMaxAge());
    }

    @Test
    void invalidatesSessions() {
        final var sessionStub = new Stub();
        final var session = sessionStub.as(HttpSession.class);
        WebUtil.invalidateSession(session);
        assertEquals(List.of("invalidate"), sessionStub.calls);
        WebUtil.invalidateSession((HttpSession) null);

        final var sessionStub2 = new Stub();
        final var request = new Stub().answer("getSession", sessionStub2.as(HttpSession.class))
                .as(HttpServletRequest.class);
        WebUtil.invalidateSession(request);
        assertEquals(List.of("invalidate"), sessionStub2.calls);
        WebUtil.invalidateSession(new Stub().as(HttpServletRequest.class));
        WebUtil.invalidateSession((HttpServletRequest) null);
    }

    @Test
    void stripsPrefixedParameters() {
        final Map<String, Object> map = new LinkedHashMap<>();
        map.put("p_a", new String[] { "1", "2" });
        map.put("p_b", "x");
        map.put("other", new String[] { "3" });
        final Properties properties = WebUtil.stripPrefixedRequestParameter("p_", map);
        assertEquals(2, properties.size());
        assertEquals("1", properties.get("a"));
        assertEquals("x", properties.get("b"));

        final var request = requestWithParameters(Map.of("p_a", new String[] { "9" }));
        assertEquals("9", WebUtil.stripPrefixedRequestParamater("p_", request).get("a"));
    }

    @Test
    void buildsQueryStrings() {
        final Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", new String[] { "1", "2" });
        map.put("b", new String[] { "x y" });
        map.put("c", "single");
        map.put("d", new String[] { null, "kept" });
        map.put("e", new String[0]);
        assertEquals("a=1&a=2&b=x+y&c=single&d=kept&e=", WebUtil.toQueryString(map));
        assertNull(WebUtil.toQueryString(new HashMap<>()));
        assertNull(WebUtil.toQueryString(Map.of("a", new String[] { null })));

        final var request = requestWithParameters(Map.of("q", new String[] { "a&b" }));
        assertEquals("q=a%26b", WebUtil.toQueryString(request));
    }

    @Test
    void escapesHtml() {
        assertNull(WebUtil.replaceHtmlMetaCharacters((String[]) null));
        assertNull(WebUtil.replaceHtmlMetaCharacters((Object) null));
        final String[] values = { "<a>", "b" };
        final String[] result = WebUtil.replaceHtmlMetaCharacters(values);
        assertSame(values, result);
        assertFalse(result[0].contains("<"));
        assertEquals("b", result[1]);
        assertFalse(WebUtil.replaceHtmlMetaCharacters((Object) "<b>").contains("<"));
        assertFalse(WebUtil.replaceHtmlMetaCharacters("<b>").contains(">"));
    }

    @Test
    void displayMethodsDoNotFail() {
        final Map<String, String[]> parameters = new LinkedHashMap<>();
        parameters.put("b", new String[] { "2" });
        parameters.put("a", new String[] { "1" });
        final var request = new Stub().answer("getParameterMap", parameters)
                .answerWith("getParameter", args -> "v")
                .answerWith("getAttributeNames", args -> Collections.enumeration(List.of("x")))
                .answerWith("getAttribute", args -> "val")
                .answerWith("getHeaderNames", args -> Collections.enumeration(List.of("h")))
                .answerWith("getHeader", args -> "hv").as(HttpServletRequest.class);
        WebUtil.displayRequestParameters(request);
        WebUtil.displayRequestAttributes(request);
        WebUtil.displayRequestHeaders(request);
    }

    @Test
    void convertsParametersToHiddenInputs() {
        final var request = requestWithParameters(Map.of("k", new String[] { "v1", "v2" }));
        final String html = WebUtil.convertRequestParametersToHiddenHtmlInputs(request);
        assertEquals("<input type=\"hidden\" name=\"k\" value=\"v1\" /> <input type=\"hidden\" name=\"k\" value=\"v2\" /> ",
                html);
        final Map<String, String[]> withNull = new HashMap<>();
        withNull.put("k", null);
        assertEquals("", WebUtil.convertRequestParametersToHiddenHtmlInputs(requestWithParameters(withNull)));
    }

    @Test
    void checkedAttribute() {
        assertEquals("checked=\"checked\"", WebUtil.toHtmlCheckedUnchecked(true));
        assertEquals("", WebUtil.toHtmlCheckedUnchecked(false));
    }

    @Test
    void forwardsAndRedirects() {
        final var dispatcherStub = new Stub();
        final var dispatcher = dispatcherStub.as(RequestDispatcher.class);
        final var request = new Stub().answer("getRequestDispatcher", dispatcher).as(HttpServletRequest.class);
        final var response = new Stub().as(HttpServletResponse.class);
        assertTrue(WebUtil.forward(request, response, "/page"));
        assertEquals(List.of("forward"), dispatcherStub.calls);
        assertFalse(WebUtil.forward(request, response, null));
        assertFalse(WebUtil.forward(new Stub().as(HttpServletRequest.class), response, "/page"));

        final var failing = new Stub().answerWith("forward", args -> {
            throw new ServletException("no");
        });
        final var failingRequest = new Stub().answer("getRequestDispatcher", failing.as(RequestDispatcher.class))
                .as(HttpServletRequest.class);
        assertFalse(WebUtil.forward(failingRequest, response, "/page"));

        final var responseStub = new Stub();
        assertTrue(WebUtil.redirect(request, responseStub.as(HttpServletResponse.class), "/next"));
        assertEquals("/next", responseStub.arguments.get(0)[0]);
        assertFalse(WebUtil.redirect(request, response, null));
        final var failingResponse = new Stub().answerWith("sendRedirect", args -> {
            throw new java.io.IOException("no");
        }).as(HttpServletResponse.class);
        assertFalse(WebUtil.redirect(request, failingResponse, "/next"));
    }

    @Test
    void buildsUrlParameters() {
        assertEquals("a=b", WebUtil.toUrlParameter("a", "b"));
        assertEquals("a=5", WebUtil.toUrlParameter("a", 5));
        assertEquals("a=true", WebUtil.toUrlParameter("a", true));
        assertEquals("a=1&a=2", WebUtil.toUrlParameter("a", new Object[] { "1", "2" }));
        assertEquals("a=1&a=2", WebUtil.toUrlParameter("a", Arrays.asList("1", "2")));
        assertEquals("a=1&b=2", WebUtil.toUrlParameter(new Object[] { "a", "b" }, new Object[] { "1", "2" }));
    }

    @Test
    void appendsToUrls() {
        assertNull(WebUtil.appendParameterToUrl(null, "a", new Object[] { "1" }));
        assertEquals("/p?a=1&a=2", WebUtil.appendParameterToUrl("/p", "a", new Object[] { "1", "2" }));
        assertEquals("/p?x=0&a=1", WebUtil.appendParameterToUrl("/p?x=0", "a", new Object[] { "1" }));

        assertNull(WebUtil.appendParameterToUrl(null, "a", true));
        assertEquals("/p?a=true", WebUtil.appendParameterToUrl("/p", "a", true));
        assertEquals("/p?x=0&a=false", WebUtil.appendParameterToUrl("/p?x=0", "a", false));

        assertNull(WebUtil.appendParameterToUrl(null, "a", 1));
        assertEquals("/p?a=1", WebUtil.appendParameterToUrl("/p", "a", 1));
        assertEquals("/p?x=0&a=1", WebUtil.appendParameterToUrl("/p?x=0", "a", 1));

        assertNull(WebUtil.appendParameterToUrl(null, "a", (Object) "v"));
        assertEquals("/p?a=v", WebUtil.appendParameterToUrl("/p", "a", (Object) "v"));
        assertEquals("/p?x=0&a=v", WebUtil.appendParameterToUrl("/p?x=0", "a", (Object) "v"));

        final String[] keys = { "a", "b" };
        final Object[] values = { "1", "2" };
        assertNull(WebUtil.appendParameterToUrl(null, keys, values));
        assertEquals("/p?a=1&b=2", WebUtil.appendParameterToUrl("/p", keys, values));
        assertEquals("/p?x=0&a=1&b=2", WebUtil.appendParameterToUrl("/p?x=0", keys, values));

        assertNull(WebUtil.appendQueryStringToUrl(null, "a=1"));
        assertEquals("/p", WebUtil.appendQueryStringToUrl("/p", null));
        assertEquals("/p?a=1", WebUtil.appendQueryStringToUrl("/p", "a=1"));
        assertEquals("/p?x=0&a=1", WebUtil.appendQueryStringToUrl("/p?x=0", "a=1"));

        assertNull(WebUtil.appendAnchorToUrl(null, "top"));
        assertEquals("/p#top", WebUtil.appendAnchorToUrl("/p", "top"));
        assertEquals("/p?x=0&fakeparam=ie-fix#top", WebUtil.appendAnchorToUrl("/p?x=0", "top"));
    }

    @Test
    void recognisesHtmlResponses() {
        assertFalse(WebUtil.isHTMLResponse(new Stub().as(HttpServletResponse.class)));
        assertTrue(WebUtil.isHTMLResponse(
                new Stub().answer("getContentType", "Text/HTML; charset=utf-8").as(HttpServletResponse.class)));
        assertFalse(WebUtil.isHTMLResponse(
                new Stub().answer("getContentType", "application/json").as(HttpServletResponse.class)));
    }

    @Test
    void readsAndWritesAttributes() {
        final var sessionStub = new Stub().answer("getAttribute", "value");
        final var session = sessionStub.as(HttpSession.class);
        final var request = new Stub().answer("getSession", session).answer("getAttribute", "reqValue")
                .as(HttpServletRequest.class);
        assertEquals("value", WebUtil.getAttributeFromSession(request, "k"));
        assertEquals("value", WebUtil.getAttribute(session, "k"));
        assertNull(WebUtil.getAttribute((HttpSession) null, "k"));
        assertEquals("reqValue", WebUtil.getAttribute(request, "k"));
        assertNull(WebUtil.getAttribute((HttpServletRequest) null, "k"));
        assertNull(WebUtil.getAttributeFromSession(new Stub().as(HttpServletRequest.class), "k"));

        WebUtil.setAttributeInSession(request, "k", "v");
        WebUtil.setAttributeInSession(request, "k", "v", true);
        WebUtil.setAttribute(session, "k2", "v2");
        WebUtil.setAttribute((HttpSession) null, "k3", "v3");
        assertEquals(3, sessionStub.calls.stream().filter("setAttribute"::equals).count());
        WebUtil.setAttributeInSession(new Stub().as(HttpServletRequest.class), "k", "v");
    }

    @Test
    void readsPartsOfUrls() {
        assertEquals("index.jsp", WebUtil.getRequestedPageName("http://foo.com/foo1/foo2/index.jsp"));
        assertEquals("foo2/", WebUtil.getRequestedPageName("http://foo.com/foo1/foo2/"));
        assertEquals("", WebUtil.getRequestedPageName(null));
        assertEquals("", WebUtil.getRequestedPageName("noslash"));
        assertEquals("", WebUtil.getRequestedPageName("noslash/"));

        assertEquals("app/", WebUtil.getContextPath(new Stub().answer("getContextPath", "/app").as(HttpServletRequest.class)));
        assertEquals("/", WebUtil.getContextPath(new Stub().answer("getContextPath", "").as(HttpServletRequest.class)));

        assertEquals(".jsp", WebUtil.getRequestedPageFileExtension("http://foo.com/a/index.jsp"));
        assertEquals("", WebUtil.getRequestedPageFileExtension("http://foo.com/a"));
        assertEquals(".gz", WebUtil.getRequestedPageFileExtension("a.tar.gz"));
    }
}
