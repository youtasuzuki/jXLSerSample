package jxlser.implementation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mendix.core.Core;
import com.mendix.logging.ILogNode;
import com.mendix.systemwideinterfaces.core.IContext;
import com.mendix.systemwideinterfaces.core.IMendixObject;

/**
 * Helper object exposed to jXLS templates (as context variable "mx" by default).
 *
 * Mendix proxy classes only have getters for associations owned by the entity itself.
 * This helper lets a template walk an association in the reverse direction
 * (from parent to its children), e.g.:
 *
 * <pre>
 * jx:each(items="mx.children(order,'MyModule.OrderLine','MyModule.OrderLine_Order','LineNum')" var="item" lastCell="AZ12")
 * </pre>
 *
 * Results are cached per template fill, so calling the same expression from several
 * commands (e.g. jx:each and jx:mergeCells) runs the XPath query only once.
 */
public class JxlserHelper {

	private static final ILogNode LOG = Core.getLogger("Jxlser");

	private final IContext context;
	private final Map<String, List<Object>> cache = new HashMap<>();

	public JxlserHelper(IContext context) {
		this.context = context;
	}

	/**
	 * Children of parent over a reverse association, without sorting.
	 */
	public List<Object> children(Object parent, String childEntity, String association) {
		return children(parent, childEntity, association, null, null);
	}

	/**
	 * Children of parent over a reverse association, sorted.
	 *
	 * @param sort e.g. "LineNum", "LineNum desc", "Seq asc, Text desc"
	 */
	public List<Object> children(Object parent, String childEntity, String association, String sort) {
		return children(parent, childEntity, association, sort, null);
	}

	/**
	 * Children of parent over a reverse association, sorted and filtered.
	 *
	 * @param constraint extra XPath constraint(s), e.g. "[IsDeleted = false()]"
	 */
	public List<Object> children(Object parent, String childEntity, String association, String sort,
			String constraint) {
		try {
			IMendixObject parentObject = toMendixObject(parent);
			if (parentObject == null) {
				return Collections.emptyList();
			}

			String key = parentObject.getId().toLong() + "|" + childEntity + "|" + association + "|"
					+ nz(sort) + "|" + nz(constraint);
			List<Object> cached = cache.get(key);
			if (cached != null) {
				return cached;
			}

			String xpath = "//" + childEntity + "[" + association + " = $parent]" + nz(constraint);
			var query = Core.createXPathQuery(xpath).setVariable("parent", parentObject.getId().toLong());
			for (String part : nz(sort).split(",")) {
				String s = part.trim();
				if (s.isEmpty()) {
					continue;
				}
				String[] tokens = s.split("\\s+");
				boolean ascending = !(tokens.length > 1 && tokens[1].equalsIgnoreCase("desc"));
				query.addSort(tokens[0], ascending);
			}

			List<Object> result = new ArrayList<>();
			for (IMendixObject mo : query.execute(context)) {
				result.add(JxlserProcessor.toProxyObject(context, mo));
			}
			cache.put(key, result);
			return result;
		} catch (Exception e) {
			LOG.error("mx.children failed: childEntity=" + childEntity + ", association=" + association
					+ ", sort=" + sort + ", constraint=" + constraint, e);
			throw new RuntimeException(e);
		}
	}

	/** Number of children (convenience for jx:mergeCells rows etc.). */
	public int count(Object parent, String childEntity, String association) {
		return children(parent, childEntity, association).size();
	}

	public int count(Object parent, String childEntity, String association, String sort) {
		return children(parent, childEntity, association, sort).size();
	}

	public int count(Object parent, String childEntity, String association, String sort, String constraint) {
		return children(parent, childEntity, association, sort, constraint).size();
	}

	private static IMendixObject toMendixObject(Object proxy) throws Exception {
		if (proxy == null) {
			return null;
		}
		if (proxy instanceof IMendixObject) {
			return (IMendixObject) proxy;
		}
		return (IMendixObject) proxy.getClass().getMethod("getMendixObject").invoke(proxy);
	}

	private static String nz(String s) {
		return s == null ? "" : s;
	}
}
