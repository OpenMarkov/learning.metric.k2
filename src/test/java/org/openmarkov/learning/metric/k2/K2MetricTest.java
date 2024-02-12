/*
 * Copyright (c) CISIAD, UNED, Spain,  2018. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.learning.metric.k2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import org.openmarkov.core.action.AddLinkEdit;
import org.openmarkov.core.action.InvertLinkEdit;
import org.openmarkov.core.action.RemoveLinkEdit;
import org.openmarkov.core.exception.NodeNotFoundException;
import org.openmarkov.core.io.database.CaseDatabase;
import org.openmarkov.core.model.network.NodeType;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
//import org.openmarkov.io.database.elvira.ElviraDataBaseIO;

import java.util.ArrayList;
import java.util.List;


public class K2MetricTest {

	private final double maxError = 1E-6;
	private final double expectedScore = -4000.78240936;
	private final double expectedScoreLinkAdded = 257.51502261;
	private final double expectedScoreLinkInverted = -0.01248867;
	private final double expectedScoreLinkRemoved = -257.50253393;
	ProbNet probNet;
	K2Metric metric;
	private String dbFilename = "/learnTestDataBase.dbc";

	//@Before
	public void setUp() throws Exception {
		//TODO Commented and making CaseDatabase = null until fixing Elvira database parser with antlr4
		//ElviraDataBaseIO databaseIO = new ElviraDataBaseIO();
		//CaseDatabase database = databaseIO.load(getClass().getResource(dbFilename).getFile());
		CaseDatabase database = null;
		probNet = new ProbNet();

		for (Variable variable : database.getVariables()) {
			probNet.addNode(variable, NodeType.CHANCE);
		}
		List<Integer> variableIndex = new ArrayList<Integer>();
		for (int i = 0; i < probNet.getNumNodes(); i++) {
			variableIndex.add(i);
		}

		metric = new K2Metric();
		metric.init(probNet, database);
	}

	//@Test
	public void testScores() {
		assertEquals(expectedScore, metric.getScore(), maxError);
	}

	//@Test
	public void testScoreLinkAdded() throws NodeNotFoundException {
		AddLinkEdit edition = new AddLinkEdit(probNet, probNet.getVariable("E"), probNet.getVariable("D"), true);
		assertEquals(expectedScoreLinkAdded, metric.getScore(edition), maxError);
	}

	//@Test
	public void testScoreLinkInverted() throws Exception {
		AddLinkEdit auxiliarEdition = new AddLinkEdit(probNet, probNet.getVariable("E"), probNet.getVariable("D"),
				true);

		probNet.doEdit(auxiliarEdition);

		InvertLinkEdit edition = new InvertLinkEdit(probNet, probNet.getVariable("E"), probNet.getVariable("D"), true);
		assertEquals(expectedScoreLinkInverted, metric.getScore(edition), maxError);
	}

	//@Test
	public void testScoreLinkRemoved() throws Exception {
		AddLinkEdit auxiliarEdition = new AddLinkEdit(probNet, probNet.getVariable("D"), probNet.getVariable("E"),
				true);

		probNet.doEdit(auxiliarEdition);

		RemoveLinkEdit edition = new RemoveLinkEdit(probNet, probNet.getVariable("D"), probNet.getVariable("E"), true);
		assertEquals(expectedScoreLinkRemoved, metric.getScore(edition), maxError);
	}
}
