/*
 * Copyright (c) 2026 FabricMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.fabricmc.mappingio.test.tests.tree;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.fabricmc.mappingio.MappedElementKind;
import net.fabricmc.mappingio.tree.MappingTreeView;
import net.fabricmc.mappingio.tree.MemoryMappingTree;

public class ElementNamespaceLookupTest {
	private int source;
	private int target;
	private int unknown;
	private MappingTreeView.ClassMappingView cls;
	private MappingTreeView.FieldMappingView field;

	@BeforeEach
	public void setup() throws IOException {
		MemoryMappingTree mappings = new MemoryMappingTree();
		mappings.visitNamespaces("source", Collections.singletonList("target"));
		mappings.visitClass("a/A");
		mappings.visitDstName(MappedElementKind.CLASS, 0, "b/B");
		mappings.visitElementContent(MappedElementKind.CLASS);
		mappings.visitField("f", "La/A;");
		mappings.visitDstName(MappedElementKind.FIELD, 0, "renamed");
		mappings.visitElementContent(MappedElementKind.FIELD);
		mappings.visitEnd();

		cls = mappings.getClass("a/A");
		field = cls.getField("f", "La/A;");
		source = mappings.getNamespaceId("source");
		target = mappings.getNamespaceId("target");
		unknown = mappings.getNamespaceId("unknown");
	}

	@Test
	public void nameLookup() {
		assertEquals(MappingTreeView.NULL_NAMESPACE_ID, unknown);
		assertEquals("a/A", cls.getName(source));
		assertEquals("b/B", cls.getName(target));
		assertNull(cls.getName("unknown"));
		assertNull(cls.getName(unknown));
		assertEquals("f", field.getName(source));
		assertEquals("renamed", field.getName(target));
		assertNull(field.getName(unknown));
	}

	@Test
	public void descriptorLookup() {
		assertEquals("La/A;", field.getDesc(source));
		assertEquals("Lb/B;", field.getDesc(target));
		assertNull(field.getDesc("unknown"));
		assertNull(field.getDesc(unknown));
	}
}
